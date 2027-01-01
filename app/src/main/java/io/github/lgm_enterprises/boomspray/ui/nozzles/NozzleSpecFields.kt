package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.NozzleChart
import io.github.lgm_enterprises.boomspray.domain.model.NozzleLimit
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm
import io.github.lgm_enterprises.boomspray.ui.common.HelpText
import io.github.lgm_enterprises.boomspray.ui.common.NumberField

/** Narrower than the default, so the longest colour name fits. */
private val PADDING = PaddingValues(horizontal = 12.dp)

/** Nozzle size, pressure and limit, which set the rated flow. The type only gives the recommended pressure. */
@Composable
fun NozzleSpecFields(spec: NozzleSpecForm, actions: NozzleActions, modifier: Modifier = Modifier) {
    val onChange = actions.onSpecChange
    var showChart by rememberSaveable { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SizePicker(spec.size, Modifier.weight(1f)) { onChange(spec.copy(size = it)) }
            NumberField(
                value = spec.pressure,
                onValueChange = { onChange(spec.withPressure(it)) },
                label = "Pressure",
                modifier = Modifier.weight(1f),
                unit = spec.unit.label,
                error = if (spec.pressureInvalid) highestPressure(spec.unit) else null,
                onUnitClick = actions.onPressureUnit,
            )
        }
        NozzleTypePicker(spec.type, spec.model) { type, model -> onChange(spec.copy(type = type, model = model)) }
        val tip = pressureTip(spec.toSpec(), spec.unit)
        HelpText(tip.text, warning = tip.warning)
        LimitRow(spec.limit, onPick = { onChange(spec.copy(limit = it)) }, onShowChart = { showChart = true })
    }
    if (showChart) NozzleChartDialog(spec.toSpec(), spec.unit) { showChart = false }
}

private fun highestPressure(unit: PressureUnit): String =
    "Up to ${Format.num(unit.fromBar(NozzleChart.MAX_BAR), 0)} ${unit.label}"

@Composable
private fun SizePicker(size: NozzleSize?, modifier: Modifier, onPick: (NozzleSize) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth(), contentPadding = PADDING) {
            if (size == null) Text("Nozzle size") else SizeLabel(size)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            NozzleSize.entries.forEach { choice ->
                DropdownMenuItem(
                    text = { SizeLabel(choice) },
                    onClick = {
                        open = false
                        onPick(choice)
                    },
                )
            }
        }
    }
}

/** The limit toggle, with the button that opens the chart. */
@Composable
private fun LimitRow(limit: NozzleLimit, onPick: (NozzleLimit) -> Unit, onShowChart: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Limit")
        NozzleLimit.entries.forEach { choice ->
            FilterChip(
                selected = choice == limit,
                onClick = { onPick(choice) },
                label = { Text("±${choice.percent}%") },
            )
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onShowChart) { Text("Flow chart") }
    }
}
