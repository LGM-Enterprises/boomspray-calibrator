package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.NozzleChart
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.pressureNumber

internal val CHART_COLUMN_WIDTH = 56.dp
private val SIZE_WIDTH = 104.dp
private val CELL_SHAPE = RoundedCornerShape(6.dp)

/** Pressures along the top. The size column stays put while the rest scrolls. */
@Composable
internal fun ChartHeader(columns: List<Double>, unit: PressureUnit, sideways: ScrollState) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text("Size", Modifier.width(SIZE_WIDTH), fontWeight = FontWeight.SemiBold)
        Row(Modifier.weight(1f).horizontalScroll(sideways)) {
            columns.forEach { bar ->
                Text(
                    "${headerNumber(bar, unit)}\n${unit.label}",
                    Modifier.width(CHART_COLUMN_WIDTH),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

/** Whole kPa and psi, which is close enough for a heading. */
private fun headerNumber(bar: Double, unit: PressureUnit): String =
    if (unit == PressureUnit.BAR) pressureNumber(bar, unit) else Format.num(unit.fromBar(bar), 0)

/** One size. Only the cell for the job's size and pressure is highlighted, or the whole line if there is no pressure. */
@Composable
internal fun ChartRow(size: NozzleSize, columns: List<Double>, spec: NozzleSpec, sideways: ScrollState) {
    val pressure = spec.pressureBar
    val own = size == spec.size
    val system = LocalUnitSystem.current
    val line = if (own && pressure == null) Modifier.background(MaterialTheme.colorScheme.secondaryContainer) else Modifier
    Row(Modifier.fillMaxWidth().then(line), verticalAlignment = Alignment.CenterVertically) {
        SizeCell(size)
        Row(Modifier.weight(1f).horizontalScroll(sideways)) {
            columns.forEach { bar ->
                FlowCell(
                    flow = Format.amount(Measure.FLOW, NozzleChart.flowLMin(size, bar), system).value,
                    highlighted = own && pressure != null && NozzleChart.isSameColumn(bar, pressure),
                )
            }
        }
    }
}

@Composable
private fun SizeCell(size: NozzleSize) {
    Row(
        modifier = Modifier.width(SIZE_WIDTH).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SizeDot(size)
        Column {
            Text(size.code, fontWeight = FontWeight.SemiBold)
            Text(size.colour, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun FlowCell(flow: String, highlighted: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val mark = if (highlighted) {
        Modifier
            .background(scheme.primaryContainer, CELL_SHAPE)
            .border(2.dp, scheme.primary, CELL_SHAPE)
            .semantics { contentDescription = "$flow, your nozzles" }
    } else {
        Modifier
    }
    Text(
        flow,
        Modifier.width(CHART_COLUMN_WIDTH).then(mark).padding(vertical = 8.dp),
        color = if (highlighted) scheme.onPrimaryContainer else scheme.onSurface,
        fontWeight = if (highlighted) FontWeight.Bold else null,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
}
