package io.github.lgm_enterprises.boomspray.ui.nozzles

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.lgm_enterprises.boomspray.ui.CalibratorViewModel
import io.github.lgm_enterprises.boomspray.ui.voice.NozzlePrompts
import io.github.lgm_enterprises.boomspray.ui.voice.rememberEar
import io.github.lgm_enterprises.boomspray.ui.voice.rememberSpeaker

/** The nozzle test for as long as its caller is on screen. */
@Composable
fun rememberNozzleTest(vm: CalibratorViewModel): NozzleTest {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val scope = rememberCoroutineScope()
    val speaker = rememberSpeaker(vm.voiceOn, vm.voiceName)
    val ear = rememberEar(vm.voiceOn && vm.voiceInputOn)
    val focus = rememberSaveable { mutableStateOf<Int?>(null) }
    // The timer is made before the test that it reports to.
    val current = remember { arrayOfNulls<NozzleTest>(1) }
    val timer = rememberTimerState(
        onSecond = { left -> if (left in 1..NozzlePrompts.BEEP_FROM_SECONDS) TimerAlerts.tick() },
        onFinished = { nozzle -> current[0]?.finished(nozzle) },
    )
    val test = remember(vm, timer, speaker, ear, lifecycle) {
        val inSight = { lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) }
        val voice = TestVoice(speaker, ear, scope, inSight) {
            Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
        }
        NozzleTest(vm, timer, voice, focus)
    }
    current[0] = test
    DisposableEffect(test) { onDispose { test.stopListening() } }
    // Never listen while the app is out of sight.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { test.typeInstead() }
    KeepScreenOn(timer.running || test.listening != null)
    return test
}
