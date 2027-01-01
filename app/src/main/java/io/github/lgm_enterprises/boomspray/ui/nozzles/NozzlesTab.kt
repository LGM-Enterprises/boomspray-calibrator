package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm
import io.github.lgm_enterprises.boomspray.ui.common.NumberField
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth
import io.github.lgm_enterprises.boomspray.ui.parseNonNegative
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/** Callbacks for the Nozzles tab. [onFocusHandled] clears a "jump to next nozzle" request. */
data class NozzleActions(
    val onCountChange: (Int) -> Unit,
    val onSpecChange: (NozzleSpecForm) -> Unit,
    val onReadingChange: (Int, String) -> Unit,
    val onFocusHandled: () -> Unit,
)

/**
 * Tab 1: nozzle count, size and pressure, readings and the rated flow check, with the timer pinned at the bottom.
 * A plain scrolling Column (not LazyColumn) so the keyboard's Next key can reach every nozzle box.
 * When [focusNext] is true, the first nozzle without a reading gets the cursor.
 */
@Composable
fun NozzlesTab(
    form: JobForm,
    summary: NozzleSummary?,
    timer: TimerState,
    focusNext: Boolean,
    actions: NozzleActions,
    modifier: Modifier = Modifier,
) {
    val next = form.firstBlankReading()
    val requesters = remember(form.nozzleCount) { List(form.nozzleCount) { FocusRequester() } }
    LaunchedEffect(focusNext) {
        if (!focusNext) return@LaunchedEffect
        next?.let { requesters.getOrNull(it)?.requestFocus() }
        actions.onFocusHandled()
    }
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).readableWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NozzleCountRow(form.nozzleCount, actions.onCountChange)
            NozzleSpecFields(form.nozzleSpec, actions.onSpecChange, Modifier.tutorialTarget(TutorialTarget.NOZZLE_SPEC))
            repeat(form.nozzleCount) { i ->
                NozzleRow(
                    number = i + 1,
                    text = form.reading(i),
                    result = summary?.nozzles?.getOrNull(i),
                    enabled = form.isReadingUnlocked(i),
                    help = lockedHelp(form, i),
                    last = i == form.nozzleCount - 1,
                    modifier = Modifier.focusRequester(requesters[i]),
                    onChange = { actions.onReadingChange(i, it) },
                )
            }
            SummaryCard(summary)
        }
        TimerBar(timer, next?.plus(1), summary?.let(::outsideNozzlesText), Modifier.tutorialTarget(TutorialTarget.TIMER))
    }
}

/** Says why the first greyed-out box can't be typed in yet. */
private fun lockedHelp(form: JobForm, index: Int): String? {
    val firstLocked = !form.isReadingUnlocked(index) && form.isReadingUnlocked(index - 1)
    return if (firstLocked) "Enter nozzle $index first" else null
}

@Composable
private fun NozzleRow(
    number: Int,
    text: String,
    result: NozzleResult?,
    enabled: Boolean,
    help: String?,
    last: Boolean,
    modifier: Modifier,
    onChange: (String) -> Unit,
) {
    val invalid = text.isNotBlank() && parseNonNegative(text) == null
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NumberField(
            value = text,
            onValueChange = onChange,
            label = "Nozzle $number",
            modifier = modifier.weight(1f),
            unit = "ml",
            error = if (invalid) "Enter a number of ml" else null,
            help = help,
            enabled = enabled,
            imeAction = if (last) ImeAction.Done else ImeAction.Next,
        )
        StatusChip(number, result)
    }
}
