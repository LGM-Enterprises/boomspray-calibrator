package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.lgm_enterprises.boomspray.ui.CalibratorViewModel
import io.github.lgm_enterprises.boomspray.ui.voice.NozzlePrompts
import io.github.lgm_enterprises.boomspray.ui.voice.Speaker
import io.github.lgm_enterprises.boomspray.ui.voice.rememberSpeaker

/** Beep length, so speech starts after it. */
private const val AFTER_BEEP_MS = 1600L

/** Runs the nozzle test: the timer, the spoken prompts and which box gets the cursor. */
@Stable
class NozzleTest(
    private val vm: CalibratorViewModel,
    val timer: TimerState,
    private val speaker: Speaker,
    focus: MutableState<Int?>,
) {
    /** Nozzle whose box should get the cursor next, or null. */
    var focusOn by focus
        private set

    /** With prompts on, a short lead-in gives time to put the phone down and hold the jug. */
    fun start(nozzle: Int) {
        val total = vm.form?.nozzleCount ?: return
        speaker.say(NozzlePrompts.measuring(nozzle + 1, total))
        timer.start(nozzle, lead = if (vm.voiceOn) NozzlePrompts.LEAD_SECONDS else 0)
    }

    fun stop() {
        speaker.stop()
        timer.stop()
    }

    fun readBack(nozzle: Int) {
        val form = vm.form ?: return
        val result = vm.result?.nozzles?.nozzles?.getOrNull(nozzle) ?: return
        NozzlePrompts.reading(result, form.firstBlankReading() == null)?.let { speaker.say(it) }
    }

    fun focusHandled() {
        focusOn = null
    }
}

@Composable
fun rememberNozzleTest(vm: CalibratorViewModel): NozzleTest {
    val speaker = rememberSpeaker(vm.voiceOn)
    val focus = rememberSaveable { mutableStateOf<Int?>(null) }
    val timer = rememberTimerState(
        onSecond = { left -> NozzlePrompts.countdown(left)?.let { speaker.say(it) } },
        onFinished = { nozzle ->
            // During the tutorial the cursor stays put, so the keyboard doesn't cover the bubbles.
            if (vm.tutorialStep.value == null) {
                focus.value = nozzle
                speaker.say(NozzlePrompts.timeUp(nozzle + 1), AFTER_BEEP_MS)
            }
        },
    )
    return remember(vm, timer, speaker) { NozzleTest(vm, timer, speaker, focus) }
}
