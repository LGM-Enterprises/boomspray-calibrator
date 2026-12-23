package io.github.lgm_enterprises.boomspray.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.lgm_enterprises.boomspray.BoomsprayApp
import io.github.lgm_enterprises.boomspray.data.JobRepository
import io.github.lgm_enterprises.boomspray.domain.Calculator
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.JobSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Holds the open job, recalculates on every change and saves it automatically. */
class CalibratorViewModel(
    private val repo: JobRepository,
    private val calculator: Calculator,
) : ViewModel() {

    private val _form = MutableStateFlow<JobForm?>(null)
    val form: StateFlow<JobForm?> = _form.asStateFlow()

    val result: StateFlow<CalcResult?> = _form
        .map { f -> f?.let { calculator.calculate(it.toJob()) } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val jobs: StateFlow<List<JobSummary>> = repo.observeJobs()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val saveLock = Mutex()

    init {
        viewModelScope.launch { open(repo.latest() ?: createJob()) }
    }

    fun setNozzleCount(count: Int) = update {
        it.copy(nozzleCount = count.coerceIn(Job.MIN_NOZZLES, Job.MAX_NOZZLES))
    }

    fun setReading(index: Int, text: String) = update { it.withReading(index, text) }

    fun setSetup(field: SetupField, text: String) = update { it.copy(setup = it.setup + (field to text)) }

    fun addAdditive() = update { it.copy(additives = it.additives + AdditiveForm("", "")) }

    fun setAdditiveName(index: Int, name: String) = updateAdditive(index) { it.copy(name = name) }

    fun setAdditiveMl(index: Int, ml: String) = updateAdditive(index) { it.copy(ml = ml) }

    fun removeAdditive(index: Int) = update {
        it.copy(additives = it.additives.filterIndexed { i, _ -> i != index })
    }

    fun newJob() {
        viewModelScope.launch { open(createJob()) }
    }

    fun openJob(id: Long) {
        viewModelScope.launch { repo.load(id)?.let { open(it) } }
    }

    fun renameJob(id: Long, name: String) {
        val clean = name.trim().ifEmpty { return }
        if (_form.value?.id == id) return update { it.copy(name = clean) }
        viewModelScope.launch { repo.load(id)?.let { repo.save(it.copy(name = clean)) } }
    }

    fun deleteJob(id: Long) {
        viewModelScope.launch {
            saveLock.withLock { repo.delete(id) }
            if (_form.value?.id == id) open(repo.latest() ?: createJob())
        }
    }

    private fun updateAdditive(index: Int, change: (AdditiveForm) -> AdditiveForm) = update { f ->
        f.copy(additives = f.additives.mapIndexed { i, a -> if (i == index) change(a) else a })
    }

    /** Applies an edit, then saves it in order so no edit is lost. */
    private fun update(change: (JobForm) -> JobForm) {
        val next = _form.value?.let(change) ?: return
        _form.value = next
        viewModelScope.launch { saveLock.withLock { repo.save(next.toJob()) } }
    }

    private fun open(job: Job) {
        _form.value = JobForm.from(job)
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
                CalibratorViewModel(app.jobRepository, app.calculator)
            }
        }
    }
}
