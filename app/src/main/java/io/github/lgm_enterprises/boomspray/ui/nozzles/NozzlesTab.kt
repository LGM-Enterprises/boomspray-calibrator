package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth

/**
 * Tab 1: nozzle details, readings and the rated flow check, with the main button pinned at the bottom.
 * The countdown covers the whole tab while it runs.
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
    LaunchedEffect(state.focusOn) {
        val index = state.focusOn ?: return@LaunchedEffect
        requesters.getOrNull(index)?.requestFocus()
        actions.onFocusHandled()
    }
    val next = form.firstBlankReading()
    val typing = focused?.takeIf { it < form.nozzleCount }
    // The page stays in place under the countdown, but screen readers only see the countdown.
    val hidden = if (timer.running) Modifier.clearAndSetSemantics {} else Modifier
    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().then(hidden)) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).readableWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NozzleSetupCard(form, summary, state.voiceOn, startedReading = typing != null, actions)
                // Not while typing: the card would push the box down, and half a number always looks low.
                if (next == null && typing == null) ProblemCard(summary, actions.onStartTimer)
                ProgressLine(form, summary)
                ReadingList(form, summary, typing ?: next, requesters, actions, onCursor)
                FlowCard(summary)
            }
            NozzleBar(typing, next, actions)
        }
        if (timer.running) CountdownPanel(timer, form.nozzleCount, actions.onStopTimer)
    }
}

/**
 * The box with the cursor after box [index] gains or loses it.
 * The old box can report after the new one, so it only clears its own entry.
 */
internal fun cursorBox(now: Int?, index: Int, gained: Boolean): Int? = when {
    gained -> index
    now == index -> null
    else -> now
}
