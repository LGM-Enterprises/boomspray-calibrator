package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.TitledCard
import io.github.lgm_enterprises.boomspray.ui.common.isLargeText
import io.github.lgm_enterprises.boomspray.ui.common.leaveOnDone
import io.github.lgm_enterprises.boomspray.ui.common.numberKeyboard
import io.github.lgm_enterprises.boomspray.ui.common.rememberNumberText
import io.github.lgm_enterprises.boomspray.ui.parseNonNegative
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

private val ROW_HEIGHT = 56.dp

/**
 * The boxes' focus. [requesters] has one for each nozzle and [current] stays with the highlighted box.
 * [onFocus] reports each box as it gains (true) or loses (false) the cursor.
 */
class ReadingFocus(
    val requesters: List<FocusRequester>,
    val current: BringIntoViewRequester,
    val onFocus: (Int, Boolean) -> Unit,
)

/**
 * One line per nozzle. [current] is the one being typed in, or the next to do, and is highlighted.
 * Not a lazy list, so the keyboard's Next key can reach every nozzle.
 */
@Composable
fun ReadingList(
    form: JobForm,
    summary: NozzleSummary,
    current: Int?,
    focus: ReadingFocus,
    actions: NozzleActions,
) {
    TitledCard("Calibration", Modifier.tutorialTarget(TutorialTarget.READINGS)) {
        repeat(form.nozzleCount) { i ->
            if (i > 0) HorizontalDivider()
            val row = ReadingRowState(
                number = i + 1,
                text = form.reading(i),
                result = summary.nozzles.getOrNull(i),
                enabled = form.isReadingUnlocked(i),
                current = i == current,
                last = i == form.nozzleCount - 1,
            )
            ReadingRow(
                row = row,
                onChange = { actions.onReadingChange(i, it) },
                onFocus = { focus.onFocus(i, it) },
                modifier = Modifier
                    .then(if (row.current) Modifier.bringIntoViewRequester(focus.current) else Modifier)
                    .focusRequester(focus.requesters[i]),
            )
        }
    }
}

private data class ReadingRowState(
    val number: Int,
    val text: String,
    val result: NozzleResult?,
    val enabled: Boolean,
    val current: Boolean,
    val last: Boolean,
)

/** The whole line is the text box, so tapping anywhere on it starts typing. */
@Composable
private fun ReadingRow(
    row: ReadingRowState,
    onChange: (String) -> Unit,
    onFocus: (Boolean) -> Unit,
    modifier: Modifier,
) {
    var hasFocus by remember { mutableStateOf(false) }
    val text = rememberNumberText(row.text, allowDecimal = true, onChange)
    val scheme = MaterialTheme.colorScheme
    BasicTextField(
        value = text.shown,
        onValueChange = text.onChange,
        modifier = modifier.fillMaxWidth().onFocusChanged {
            text.onFocus(it)
            if (it.isFocused != hasFocus) {
                hasFocus = it.isFocused
                onFocus(hasFocus)
            }
        },
        enabled = row.enabled,
        textStyle = MaterialTheme.typography.titleLarge.copy(color = scheme.onSurface, fontWeight = FontWeight.Medium),
        keyboardOptions = numberKeyboard(allowDecimal = true, if (row.last) ImeAction.Done else ImeAction.Next),
        keyboardActions = leaveOnDone(),
        singleLine = true,
        cursorBrush = SolidColor(scheme.primary),
        decorationBox = { box -> ReadingLine(row, box) },
    )
}

@Composable
private fun ReadingLine(row: ReadingRowState, box: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val highlight =
        if (row.current) Modifier.background(scheme.surfaceContainerHigh).border(3.dp, scheme.primary) else Modifier
    val line = Modifier
        .fillMaxWidth()
        .then(highlight)
        .heightIn(min = ROW_HEIGHT)
        .padding(horizontal = 16.dp, vertical = 8.dp)
    val gap = Arrangement.spacedBy(12.dp)
    if (isLargeText()) {
        Column(line, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), gap, Alignment.CenterVertically) {
                NozzleName(row, Modifier.weight(1f))
                ReadingVerdict(row.result, invalid(row))
            }
            Row(Modifier.fillMaxWidth(), gap, Alignment.CenterVertically) {
                ReadingValue(row, Modifier.weight(1f), box)
            }
        }
    } else {
        Row(line, gap, Alignment.CenterVertically) {
            NozzleName(row, Modifier.widthIn(min = 80.dp))
            ReadingValue(row, Modifier.weight(1f), box)
            ReadingVerdict(row.result, invalid(row))
        }
    }
}

private fun invalid(row: ReadingRowState) = row.text.isNotBlank() && parseNonNegative(row.text) == null

@Composable
private fun NozzleName(row: ReadingRowState, modifier: Modifier) {
    Text(
        "Nozzle ${row.number}",
        modifier = modifier,
        color = if (row.current) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = if (row.current) FontWeight.Bold else null,
    )
}

@Composable
private fun ReadingValue(row: ReadingRowState, modifier: Modifier, box: @Composable () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Box(modifier, contentAlignment = Alignment.CenterStart) {
        if (row.current && row.text.isEmpty()) {
            Text("Reading", color = muted, style = MaterialTheme.typography.titleLarge)
        }
        box()
    }
    if (row.current || row.text.isNotEmpty()) Text(Measure.READING.unit(LocalUnitSystem.current).label, color = muted)
}
