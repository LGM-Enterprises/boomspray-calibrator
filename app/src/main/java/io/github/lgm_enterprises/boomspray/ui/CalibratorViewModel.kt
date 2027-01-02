package io.github.lgm_enterprises.boomspray.ui

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.lgm_enterprises.boomspray.BoomsprayApp
import io.github.lgm_enterprises.boomspray.data.JobRepository
import io.github.lgm_enterprises.boomspray.data.TutorialPrefs
import io.github.lgm_enterprises.boomspray.data.UnitPrefs
import io.github.lgm_enterprises.boomspray.data.VoicePrefs
import io.github.lgm_enterprises.boomspray.domain.Calculator
import io.github.lgm_enterprises.boomspray.domain.model.AreaUnit
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.JobSummary
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.tutorial.DemoJobs
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialScript
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Holds the open job, recalculates on every change and saves it automatically. */
class CalibratorViewModel(
    private val repo: JobRepository,
    private val calculator: Calculator,
    private val tutorialPrefs: TutorialPrefs,
    private val voicePrefs: VoicePrefs,
    private val unitPrefs: UnitPrefs,
) : ViewModel() {

    /** Compose state rather than a flow, so a text box sees each key press before the next one arrives. */
    var form by mutableStateOf<JobForm?>(null)
        private set

    val result: CalcResult? by derivedStateOf { form?.let { calculator.calculate(it.toJob()) } }

    val jobs: StateFlow<List<JobSummary>> = repo.observeJobs()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Index of the tutorial bubble on screen, or null when the tutorial isn't running. */
    private val _tutorialStep = MutableStateFlow<Int?>(null)
    val tutorialStep: StateFlow<Int?> = _tutorialStep.asStateFlow()

    /** Whether the app speaks prompts during the nozzle test. */
    var voiceOn by mutableStateOf(voicePrefs.on)
        private set

    /** The phone's name for the chosen voice, or null for its usual one. */
    var voiceName by mutableStateOf(voicePrefs.voiceName)
        private set

    /** Whether readings are taken by voice, when spoken prompts are also on. */
    var voiceInputOn by mutableStateOf(voicePrefs.inputOn)
        private set

    /** Whether the nozzle details are open for changes. The nozzle tests are hidden until they are done. */
    var nozzleSetupOpen by mutableStateOf(true)
        private set

    private val saveLock = Mutex()
    private val demo = DemoJobs(repo, tutorialPrefs)

    init {
        viewModelScope.launch {
            saveLock.withLock { demo.clearLeftover() }
            open(repo.latest() ?: createJob())
            if (!tutorialPrefs.seen) _tutorialStep.value = 0
        }
    }

    fun changeVoice(on: Boolean) {
        voiceOn = on
        voicePrefs.on = on
    }

    fun changeVoiceInput(on: Boolean) {
        voiceInputOn = on
        voicePrefs.inputOn = on
    }

    fun chooseVoice(name: String?) {
        voiceName = name
        voicePrefs.voiceName = name
    }

    fun setNozzleCount(count: Int) = update {
        it.copy(nozzleCount = count.coerceIn(Job.MIN_NOZZLES, Job.MAX_NOZZLES))
    }

    fun setReading(index: Int, text: String) = update { it.withReading(index, text) }

    /** Shown in the user's own unit, whichever one [spec] came in. */
    fun setNozzleSpec(spec: NozzleSpecForm) = update {
        it.copy(nozzleSpec = spec.inUnit(unitPrefs.pressure), droplets = it.droplets.noting(spec.type, spec.model))
    }

    /** Opening the nozzle details again keeps every reading. */
    fun openNozzleSetup(open: Boolean) {
        nozzleSetupOpen = open
    }

    /** Moves on to the next pressure unit and remembers it for every job. */
    fun nextPressureUnit() {
        val spec = form?.nozzleSpec ?: return
        unitPrefs.pressure = spec.unit.next()
        setNozzleSpec(spec)
    }

    fun setSetup(field: SetupField, text: String) = update { it.withSetup(field, text) }

    /** For the tutorial, whose example paddock is in hectares whatever the user's unit. */
    fun setPaddockHa(text: String) = update {
        it.inAreaUnit(AreaUnit.HECTARES).withSetup(SetupField.AREA, text).inAreaUnit(unitPrefs.area)
    }

    /** Switches between hectares and acres, and remembers it for every job. */
    fun nextAreaUnit() {
        unitPrefs.area = unitPrefs.area.other()
        update { it.inAreaUnit(unitPrefs.area) }
    }

    /** Changes every unit at once, and remembers them for every job. */
    fun chooseUnits(system: UnitSystem) {
        unitPrefs.system = system
        unitPrefs.pressure = system.pressure
        unitPrefs.area = system.area
        update { it.inSystem(system).inAreaUnit(system.area).copy(nozzleSpec = it.nozzleSpec.inUnit(system.pressure)) }
    }

    fun setBoom(boom: BoomSpec) = update { it.copy(boom = boom) }

    fun setDroplets(droplets: DropletSpec) = update { it.copy(droplets = droplets) }

    fun addAdditive() = update { it.copy(additives = it.additives + AdditiveForm("", "")) }

    fun setAdditiveName(index: Int, name: String) = updateAdditive(index) { it.copy(name = name) }

    fun setAdditiveMl(index: Int, ml: String) = updateAdditive(index) { it.copy(ml = ml) }

    fun removeAdditive(index: Int) = update { it.withoutAdditive(index) }

    fun newJob() {
        viewModelScope.launch { open(createJob()) }
    }

    fun openJob(id: Long) {
        viewModelScope.launch { repo.load(id)?.let { open(it) } }
    }

    fun renameJob(id: Long, name: String) {
        val clean = name.trim().ifEmpty { return }
        if (form?.id == id) return update { it.copy(name = clean) }
        viewModelScope.launch { repo.load(id)?.let { repo.save(it.copy(name = clean)) } }
    }

    fun deleteJob(id: Long) {
        viewModelScope.launch {
            saveLock.withLock { repo.delete(id) }
            if (form?.id == id) open(repo.latest() ?: createJob())
        }
    }

    /** Replays the tutorial (from the About dialog). */
    fun startTutorial() {
        if (_tutorialStep.value == null) _tutorialStep.value = 0
    }

    fun nextTutorialStep() {
        val next = (_tutorialStep.value ?: return) + 1
        if (next < TutorialScript.steps.size) _tutorialStep.value = next else endTutorial()
    }

    fun previousTutorialStep() {
        _tutorialStep.value = _tutorialStep.value?.let { (it - 1).coerceAtLeast(0) }
    }

    /** Ends the tutorial (finished or skipped): removes the example job and reopens the previous one. */
    fun endTutorial() {
        _tutorialStep.value = null
        tutorialPrefs.seen = true
        viewModelScope.launch {
            if (!demo.active) return@launch
            val back = saveLock.withLock { demo.end() }
            open(back?.let { repo.load(it) } ?: repo.latest() ?: createJob())
        }
    }

    /** Opens the tutorial's example job, unless it is already open. A quick tap can't stop it halfway and leave the job behind. */
    suspend fun beginDemo() = withContext(NonCancellable) {
        if (demo.isDemo(form?.id)) return@withContext
        val job = saveLock.withLock { demo.begin(form?.id) }
        open(job)
        // Skipped while the example job was being created: clean it up straight away.
        if (_tutorialStep.value == null) endTutorial()
    }

    private fun updateAdditive(index: Int, change: (AdditiveForm) -> AdditiveForm) = update { f ->
        f.copy(additives = f.additives.mapIndexed { i, a -> if (i == index) change(a) else a })
    }

    /** Applies an edit, then saves it in order so no edit is lost. */
    private fun update(change: (JobForm) -> JobForm) {
        val next = form?.let(change) ?: return
        form = next
        viewModelScope.launch { saveLock.withLock { repo.save(next.toJob()) } }
    }

    private fun open(job: Job) {
        val opened = JobForm.from(job, unitPrefs.pressure, unitPrefs.area, unitPrefs.system)
        form = opened
        nozzleSetupOpen = !opened.nozzleTestsStarted
    }

    private suspend fun createJob(): Job {
        val job = blankJob("Job ${jobs.value.size + 1}")
        val id = saveLock.withLock { repo.save(job) }
        return job.copy(id = id)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as BoomsprayApp
                CalibratorViewModel(app.jobRepository, app.calculator, app.tutorialPrefs, app.voicePrefs, app.unitPrefs)
            }
        }
    }
}
