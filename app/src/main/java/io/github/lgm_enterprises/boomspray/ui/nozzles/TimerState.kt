package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.delay

/** State of the one-minute collection timer. [fast] runs it in about 3 seconds (tutorial demo). */
@Stable
class TimerState(remaining: Int = SECONDS, running: Boolean = false, fast: Boolean = false) {
    var remaining by mutableIntStateOf(remaining)
        internal set
    var running by mutableStateOf(running)
        internal set
    var fast by mutableStateOf(fast)
        internal set

    fun start() {
        remaining = SECONDS
        fast = false
        running = true
    }

    /** Runs the full countdown quickly, for the tutorial. */
    fun startFast() {
        remaining = SECONDS
        fast = true
        running = true
    }

    fun stop() {
        running = false
        fast = false
        remaining = SECONDS
    }

    companion object {
        const val SECONDS = 60
        const val TICK_MS = 1000L
        const val FAST_TICK_MS = 50L

        val Saver = listSaver<TimerState, Any>(
            save = { listOf(it.remaining, it.running, it.fast) },
            restore = { TimerState(it[0] as Int, it[1] as Boolean, it[2] as Boolean) },
        )
    }
}

/**
 * Remembers a timer that keeps counting while its caller stays on screen.
 * When it reaches zero it beeps, vibrates and calls [onFinished].
 */
@Composable
fun rememberTimerState(onFinished: () -> Unit): TimerState {
    val state = rememberSaveable(saver = TimerState.Saver) { TimerState() }
    val context = LocalContext.current
    val finished by rememberUpdatedState(onFinished)
    KeepScreenOn(state.running)
    LaunchedEffect(state.running) {
        if (!state.running) return@LaunchedEffect
        while (state.remaining > 0) {
            delay(if (state.fast) TimerState.FAST_TICK_MS else TimerState.TICK_MS)
            state.remaining--
        }
        state.running = false
        state.fast = false
        TimerAlerts.finished(context)
        finished()
    }
    return state
}

/** Stops the screen turning off while the timer runs. */
@Composable
private fun KeepScreenOn(on: Boolean) {
    val view = LocalView.current
    DisposableEffect(on) {
        view.keepScreenOn = on
        onDispose { view.keepScreenOn = false }
    }
}
