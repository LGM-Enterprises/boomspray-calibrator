package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.CalibratorViewModel
import io.github.lgm_enterprises.boomspray.ui.formatInput
import io.github.lgm_enterprises.boomspray.ui.voice.Ear
import io.github.lgm_enterprises.boomspray.ui.voice.EarProblem
import io.github.lgm_enterprises.boomspray.ui.voice.NozzlePrompts
import io.github.lgm_enterprises.boomspray.ui.voice.RoundEnd
import io.github.lgm_enterprises.boomspray.ui.voice.RoundJob
import io.github.lgm_enterprises.boomspray.ui.voice.RoundQuestion
import io.github.lgm_enterprises.boomspray.ui.voice.RoundView
import io.github.lgm_enterprises.boomspray.ui.voice.Speaker
import io.github.lgm_enterprises.boomspray.ui.voice.VoiceRound
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** How the test talks and listens. [ear] is null when voice input is off. [inSight] is false while the app is hidden. */
class TestVoice(
    val speaker: Speaker,
    val ear: Ear?,
    val scope: CoroutineScope,
    val inSight: () -> Boolean,
    val onProblem: (EarProblem) -> Unit,
)

/** Runs the nozzle test: the timer, the spoken prompts, voice input and which box gets the cursor. */
@Stable
class NozzleTest(
    private val vm: CalibratorViewModel,
    val timer: TimerState,
    private val voice: TestVoice,
    focus: MutableState<Int?>,
) {
    /** Nozzle whose box should get the cursor next, or null. */
    var focusOn by focus
        private set

    /** What to show while the app listens for a reading, or null when it isn't listening. */
    var listening by mutableStateOf<RoundView?>(null)
        private set

    private var round: Job? = null

    /** With prompts on, a short lead-in gives time to put the phone down and hold the jug. */
    fun start(nozzle: Int) {
        val total = vm.form?.nozzleCount ?: return
        voice.speaker.say(NozzlePrompts.measuring(nozzle + 1, total))
        timer.start(nozzle, lead = if (vm.voiceOn) NozzlePrompts.LEAD_SECONDS else 0)
    }

    fun stop() {
        stopListening()
        voice.speaker.stop()
        timer.stop()
    }

    /** The minute is up: take the reading by voice, or put the cursor in its box. */
    fun finished(nozzle: Int) {
        // During the tutorial the cursor stays put, so the keyboard doesn't cover the bubbles.
        if (vm.tutorialStep.value != null) return
        vm.openNozzleSetup(false)
        // The timer keeps going while the app is hidden, but the microphone must not start then.
        val ear = voice.ear.takeIf { voice.inSight() }
        if (ear == null) focusOn = nozzle else listen(ear, nozzle)
    }

    fun stopListening() {
        round?.cancel()
        round = null
        listening = null
    }

    /** Leaves voice input for this reading. Once a reading is saved there is nothing to type. */
    fun typeInstead() {
        val view = listening
        stopListening()
        voice.speaker.stop()
        if (view != null && view.question != RoundQuestion.NEXT) focusOn = view.nozzle
    }

    fun focusHandled() {
        focusOn = null
    }

    private fun listen(ear: Ear, nozzle: Int) {
        stopListening()
        listening = RoundView(nozzle, RoundQuestion.READING)
        round = voice.scope.launch {
            // Otherwise the microphone hears the closing beeps and buzz.
            delay(TimerAlerts.FINISH_MS)
            val end = VoiceRound(FormRoundJob(vm), voice.speaker, ear) { listening = it }.run(nozzle)
            listening = null
            afterRound(end)
        }
    }

    private fun afterRound(end: RoundEnd) {
        when (end) {
            is RoundEnd.TimeNozzle -> start(end.nozzle)
            is RoundEnd.TypeReading -> focusOn = end.nozzle
            RoundEnd.Finished -> Unit
            is RoundEnd.Failed -> {
                voice.onProblem(end.problem)
                end.nozzle?.let { focusOn = it }
            }
        }
    }
}

private const val ML_PER_LITRE = 1000.0

/** Reads and saves the open job's readings, in the units on screen. */
private class FormRoundJob(private val vm: CalibratorViewModel) : RoundJob {
    override val expected: Double?
        get() {
            val system = vm.form?.system ?: return null
            return vm.result?.nozzles?.ratedMlMin?.let { Measure.READING.fromMetric(it, system) }
        }

    override val perLitre: Double
        get() = Measure.READING.fromMetric(ML_PER_LITRE, vm.form?.system ?: UnitSystem.METRIC)

    override fun save(nozzle: Int, amount: Double) = vm.setReading(nozzle, formatInput(amount))

    override fun nextBlank(): Int? = vm.form?.firstBlankReading()
}
