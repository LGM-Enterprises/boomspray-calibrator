package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth

/**
 * Tab 1: nozzle details, readings and the rated flow check, with the main button pinned at the bottom.
 * The tests stay hidden until the nozzle details are done. The countdown covers the whole tab while it runs.
 */
@Composable
fun NozzlesTab(
    form: JobForm,
    summary: NozzleSummary,
    timer: TimerState,
    state: NozzleTabState,
    actions: NozzleActions,
    modifier: Modifier = Modifier,
) {
    val requesters = remember(form.nozzleCount) { List(form.nozzleCount) { FocusRequester() } }
    // The box being typed in, if any. Not reset with the job, because the cursor can stay in its box.
    var focused by remember { mutableStateOf<Int?>(null) }
    val onCursor = { index: Int, gained: Boolean -> focused = cursorBox(focused, index, gained) }
    LaunchedEffect(state.setupOpen) { if (state.setupOpen) focused = null }
    FocusOnRequest(state, requesters, actions.onFocusHandled)
    val next = form.firstBlankReading()
    val typing = focused?.takeIf { it < form.nozzleCount }
    // The page stays in place under the countdown, but screen readers only see the countdown.
    val hidden = if (timer.running || state.listening != null) Modifier.clearAndSetSemantics {} else Modifier
    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().then(hidden)) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).readableWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NozzleSetupCard(form, summary, state, actions)
                if (!state.setupOpen) {
                    val typedBox = remember { BringIntoViewRequester() }
                    Problems(summary, typing, typedBox, actions.onStartTimer, hidden = state.touring)
                    ReadingList(form, summary, typing ?: next, ReadingFocus(requesters, typedBox, onCursor), actions)
                    ProgressLine(form, summary)
                    FlowCard(summary)
                }
            }
            if (!state.setupOpen) NozzleBar(typing, next, actions)
        }
        if (timer.running) CountdownPanel(timer, form.nozzleCount, actions.onStopTimer)
        else state.listening?.let { ListeningPanel(it, form.nozzleCount, actions.onStopListening) }
    }
}

/**
 * The low and high warning, which appears as soon as a reading's box is left. If the cursor has gone to another
 * box, [typedBox] is scrolled back into view once the warning has taken up its space.
 * It is [hidden] in the tutorial, where pushing the readings down would put them behind the bubble.
 */
@Composable
private fun Problems(
    summary: NozzleSummary,
    typing: Int?,
    typedBox: BringIntoViewRequester,
    onTest: (Int) -> Unit,
    hidden: Boolean,
) {
    if (hidden) return
    // Half a number always looks low, so the box being typed in isn't checked until it is left.
    val checked = summary.withoutVerdictOn(typing)
    LaunchedEffect(checked.outsideCount) {
        if (typing == null) return@LaunchedEffect
        withFrameNanos { }
        typedBox.bringIntoView()
    }
    ProblemCard(checked, onTest)
}

/** Puts the cursor in the nozzle's box that was asked for, such as when its minute is up. */
@Composable
private fun FocusOnRequest(state: NozzleTabState, requesters: List<FocusRequester>, onHandled: () -> Unit) {
    LaunchedEffect(state.focusOn, state.setupOpen) {
        // The boxes aren't there to take the cursor while the nozzle details are open.
        val index = state.focusOn?.takeIf { !state.setupOpen } ?: return@LaunchedEffect
        requesters.getOrNull(index)?.requestFocus()
        onHandled()
    }
}

/**
 * The box with the cursor after box [index] gains or loses it.
 * The old box can report after the new one, so it only clears its own entry.
 */
fun cursorBox(now: Int?, index: Int, gained: Boolean): Int? = when {
    gained -> index
    now == index -> null
    else -> now
}
