package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.common.ValueRow
import io.github.lgm_enterprises.boomspray.ui.theme.statusColors

/** Rated flow, limits and verdict for the nozzles entered so far. */
@Composable
fun SummaryCard(summary: NozzleSummary?) {
    SectionCard("Nozzle check") {
        if (summary == null || summary.tested == 0) {
            Text("Collect each nozzle's output for one minute and enter it in ml above.")
            return@SectionCard
        }
        ValueRow("Nozzles tested", summary.tested.toString())
        ValueRow("Total of all nozzles", Format.num(summary.totalMlMin, 0), "ml/min")
        if (summary.ratedMlMin == null) {
            Text("Enter the nozzle size and pressure above to check these readings.")
        } else {
            RatedFlowRows(summary)
        }
    }
}

@Composable
private fun RatedFlowRows(summary: NozzleSummary) {
    val percent = summary.spec.limit.percent
    ValueRow("Rated flow per nozzle", Format.num(summary.ratedMlMin, 0), "ml/min")
    ValueRow("Upper limit (+$percent%)", Format.num(summary.upperLimit, 0), "ml/min")
    ValueRow("Lower limit (-$percent%)", Format.num(summary.lowerLimit, 0), "ml/min")
    val bad = summary.nozzles.count { it.status == NozzleStatus.LOW || it.status == NozzleStatus.HIGH }
    Text(if (bad == 0) "All tested nozzles are within limits." else "$bad nozzle(s) outside limits: clean or replace them.")
}

/** Coloured percentage of rated flow next to a nozzle's reading. */
@Composable
fun StatusChip(result: NozzleResult?) {
    val status = result?.status ?: NozzleStatus.BLANK
    val (background, textColor) = statusColors(status)
    val percent = Format.percent(result?.ratio)
    Box(
        modifier = Modifier
            .width(72.dp)
            .background(background, RoundedCornerShape(8.dp))
            .padding(vertical = 12.dp)
            .semantics { contentDescription = spoken(result, percent) },
        contentAlignment = Alignment.Center,
    ) {
        Text(percent.ifEmpty { "-" }, color = textColor, style = MaterialTheme.typography.titleMedium)
    }
}

private fun spoken(result: NozzleResult?, percent: String): String = when (result?.status) {
    null, NozzleStatus.BLANK -> if (result?.reading == null) "No reading" else "Not checked yet"
    NozzleStatus.OK -> "$percent, within limits"
    NozzleStatus.LOW -> "$percent, too low"
    NozzleStatus.HIGH -> "$percent, too high"
}
