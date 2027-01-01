package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.NozzleChart
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.pressureNumber
import io.github.lgm_enterprises.boomspray.ui.pressureText

/** Rated flow for every size at the pressures in GRDC's guide, with the job's own nozzle highlighted. */
@Composable
fun NozzleChartDialog(spec: NozzleSpec, unit: PressureUnit, onDismiss: () -> Unit) {
    val system = LocalUnitSystem.current
    val columns = NozzleChart.columnsFor(spec.pressureBar)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Spray nozzle chart") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(chartIntro(spec, unit, system), Modifier.padding(bottom = 12.dp))
                // Shared, so the headings and every size move sideways together.
                val sideways = rememberChartScroll(columns, spec.pressureBar)
                ChartHeader(columns, unit, sideways)
                NozzleSize.entries.forEach { ChartRow(it, columns, spec, sideways) }
                Text(chartSource(unit), Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

/** Starts with the job's pressure in view, one column in from the left. */
@Composable
private fun rememberChartScroll(columns: List<Double>, pressureBar: Double?): ScrollState {
    val own = columns.indexOfFirst { pressureBar != null && NozzleChart.isSameColumn(it, pressureBar) }
    val width = with(LocalDensity.current) { CHART_COLUMN_WIDTH.roundToPx() }
    return rememberScrollState(initial = (own - 1).coerceAtLeast(0) * width)
}

private fun chartIntro(spec: NozzleSpec, unit: PressureUnit, system: UnitSystem): String {
    val note = "Rated flow in ${if (system == UnitSystem.US) "US gallons" else "litres"} per minute. " +
        "Swipe the chart sideways for more pressures."
    val rated = NozzleChart.ratedMlMin(spec) ?: return note
    val pressure = pressureText(spec.pressureBar ?: 0.0, unit)
    return "Your size ${spec.size?.code} nozzles at $pressure: ${Format.nozzleFlow(rated, system)}.\n\n$note"
}

private fun chartSource(unit: PressureUnit): String {
    val pressures = NozzleChart.PRESSURES_BAR
    val range = "${pressureNumber(pressures.first(), unit)} to ${pressureText(pressures.last(), unit)}"
    return "Sizes and flows match GRDC's Standard Nozzle Selection Guide (Oct 2024), which covers $range. " +
        "Other pressures are worked out the same way."
}
