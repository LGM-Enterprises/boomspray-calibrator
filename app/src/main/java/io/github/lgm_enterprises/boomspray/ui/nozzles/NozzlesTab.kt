package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.R
import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm
import io.github.lgm_enterprises.boomspray.ui.common.NumberField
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
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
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
                    modifier = Modifier.focusRequester(requesters[i]),
                    onChange = { actions.onReadingChange(i, it) },
                )
            }
            SummaryCard(summary)
        }
        TimerBar(timer, next?.plus(1), Modifier.tutorialTarget(TutorialTarget.TIMER))
    }
}

@Composable
private fun NozzleCountRow(count: Int, onCountChange: (Int) -> Unit) {
    var text by rememberSaveable(count) { mutableStateOf(count.toString()) }
    Row(
        modifier = Modifier.tutorialTarget(TutorialTarget.NOZZLE_COUNT),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NumberField(
            value = text,
            onValueChange = { new ->
                text = new
                new.toIntOrNull()?.let(onCountChange)
            },
            label = "Number of nozzles on the boom",
            modifier = Modifier.weight(1f),
            allowDecimal = false,
        )
        FilledTonalIconButton(onClick = { onCountChange(count - 1) }) {
            Icon(painterResource(R.drawable.ic_remove), "Remove a nozzle")
        }
        FilledTonalIconButton(onClick = { onCountChange(count + 1) }) { Icon(Icons.Filled.Add, "Add a nozzle") }
    }
}

@Composable
private fun NozzleRow(
    number: Int,
    text: String,
    result: NozzleResult?,
    enabled: Boolean,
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
            enabled = enabled,
        )
        StatusChip(result)
    }
}
