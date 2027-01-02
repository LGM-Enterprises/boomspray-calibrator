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

/**
 * State of the one-minute collection timer for one [nozzle] (an index from 0).
 * [lead] counts down first, to leave time to get the jug in place.
 * [fast] runs the minute in about 3 seconds (tutorial demo).
 */
@Stable
class TimerState(
    remaining: Int = SECONDS,
    running: Boolean = false,
    fast: Boolean = false,
    lead: Int = 0,
    nozzle: Int = 0,
) {
    var remaining by mutableIntStateOf(remaining)
        internal set
    var running by mutableStateOf(running)
        internal set
    var fast by mutableStateOf(fast)
        internal set
    var lead by mutableIntStateOf(lead)
        internal set
    var nozzle by mutableIntStateOf(nozzle)
        internal set

    fun start(nozzle: Int, lead: Int = 0) {
        this.nozzle = nozzle
        this.lead = lead
        remaining = SECONDS
        fast = false
        running = true
    }

    /** Runs the full countdown quickly, for the tutorial. */
    fun startFast() {
        nozzle = 0
        lead = 0
        remaining = SECONDS
        fast = true
        running = true
    }

    fun stop() {
        running = false
        fast = false
        lead = 0
        remaining = SECONDS
    }

    companion object {
        const val SECONDS = 60
        const val TICK_MS = 1000L
        const val FAST_TICK_MS = 50L

        val Saver = listSaver<TimerState, Any>(
            save = { listOf(it.remaining, it.running, it.fast, it.lead, it.nozzle) },
            restore = { TimerState(it[0] as Int, it[1] as Boolean, it[2] as Boolean, it[3] as Int, it[4] as Int) },
        )
    }
}

/**
 * Remembers a timer that keeps counting while its caller stays on screen.
 * It beeps when the minute starts after a lead-in. At zero it beeps, vibrates and calls [onFinished] with the nozzle.
 * The fast demo is silent.
 * [onSecond] gets the seconds left after each one, except in the fast demo.
 */
@Composable
fun rememberTimerState(onSecond: (Int) -> Unit, onFinished: (Int) -> Unit): TimerState {
    val state = rememberSaveable(saver = TimerState.Saver) { TimerState() }
    val context = LocalContext.current
    val second by rememberUpdatedState(onSecond)
    val finished by rememberUpdatedState(onFinished)
    LaunchedEffect(state.running) {
        if (!state.running) return@LaunchedEffect
        countLeadIn(state)
        while (state.remaining > 0) {
            delay(if (state.fast) TimerState.FAST_TICK_MS else TimerState.TICK_MS)
            state.remaining--
            if (!state.fast) second(state.remaining)
        }
        val demo = state.fast
        state.running = false
        state.fast = false
        if (!demo) TimerAlerts.finished(context)
        finished(state.nozzle)
    }
    return state
}

private suspend fun countLeadIn(state: TimerState) {
    if (state.lead == 0) return
    while (state.lead > 0) {
        delay(TimerState.TICK_MS)
        state.lead--
    }
    TimerAlerts.started()
}

/** Stops the screen turning off while [on]. Use it once only, because each use overrides the others. */
@Composable
fun KeepScreenOn(on: Boolean) {
    val view = LocalView.current
    DisposableEffect(on) {
        view.keepScreenOn = on
        onDispose { view.keepScreenOn = false }
    }
}
