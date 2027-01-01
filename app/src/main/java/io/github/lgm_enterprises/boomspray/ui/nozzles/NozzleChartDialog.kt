package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.NozzleChart
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.formatInput

private const val SIZE_COLUMN_WEIGHT = 2f

/** Rated flow for every size at common pressures. The job's own size is highlighted. */
@Composable
fun NozzleChartDialog(spec: NozzleSpec, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nozzle flow chart") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(chartIntro(spec), Modifier.padding(bottom = 12.dp))
                HeaderRow()
                NozzleSize.entries.forEach { SizeRow(it, highlighted = it == spec.size) }
                Text(
                    "Worked out from the ISO 10625:2018 rated flow at 3 bar.",
                    Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

private fun chartIntro(spec: NozzleSpec): String {
    val rated = NozzleChart.ratedMlMin(spec) ?: return "Rated flow in litres per minute."
    return "Your size ${spec.size?.code} nozzles at ${formatInput(spec.pressureBar)} bar: " +
        "${Format.num(rated, 0)} ml/min.\n\nRated flow in litres per minute:"
}

@Composable
private fun HeaderRow() {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp)) {
        Text("Size", Modifier.weight(SIZE_COLUMN_WEIGHT), fontWeight = FontWeight.SemiBold)
        NozzleChart.PRESSURES_BAR.forEach { bar ->
            Text("$bar bar", Modifier.weight(1f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SizeRow(size: NozzleSize, highlighted: Boolean) {
    val background = if (highlighted) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
    Row(
        modifier = Modifier.fillMaxWidth().background(background).padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(SIZE_COLUMN_WEIGHT), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
            SizeDot(size)
            Column {
                Text(size.code, fontWeight = FontWeight.SemiBold)
                Text(size.colour, style = MaterialTheme.typography.labelSmall)
            }
        }
        NozzleChart.PRESSURES_BAR.forEach { bar ->
            Text(
                Format.num(NozzleChart.flowLMin(size, bar.toDouble()), 2),
                Modifier.weight(1f),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
