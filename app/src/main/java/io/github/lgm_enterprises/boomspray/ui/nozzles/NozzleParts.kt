package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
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
    Text(outsideNozzlesText(summary)?.let { "$it Clean or replace." } ?: "All tested nozzles are within limits.")
}
    Text(if (bad == 0) "All tested nozzles are within limits." else "$bad nozzle(s) outside limits: clean or replace them.")
}

/** "2 nozzles are outside the ±5% limit.", or null when none are. */
fun outsideNozzlesText(summary: NozzleSummary): String? {
    val limit = "outside the ±${summary.spec.limit.percent}% limit."
    return when (val count = summary.outsideCount) {
        0 -> null
        1 -> "1 nozzle is $limit"
        else -> "$count nozzles are $limit"
    }
}

/** Coloured percentage of rated flow next to a nozzle's reading, with Low or High so colour isn't the only clue. */
@Composable
fun StatusChip(number: Int, result: NozzleResult?) {
    val status = result?.status ?: NozzleStatus.BLANK
    val (background, textColor) = statusColors(status)
    val percent = Format.percent(result?.ratio)
    val word = statusWord(status)
    Column(
        modifier = Modifier
            .widthIn(min = 72.dp)
            .background(background, RoundedCornerShape(8.dp))
            .padding(horizontal = 4.dp, vertical = if (word == null) 12.dp else 4.dp)
            .clearAndSetSemantics { contentDescription = "Nozzle $number, " + spoken(result, percent) },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(percent.ifEmpty { "-" }, color = textColor, style = MaterialTheme.typography.titleMedium)
        word?.let { Text(it, color = textColor, style = MaterialTheme.typography.labelLarge) }
    }
}

private fun statusWord(status: NozzleStatus): String? = when (status) {
    NozzleStatus.LOW -> "↓ Low"
    NozzleStatus.HIGH -> "↑ High"
    NozzleStatus.OK, NozzleStatus.BLANK -> null
}

private fun spoken(result: NozzleResult?, percent: String): String = when (result?.status) {
    null, NozzleStatus.BLANK -> if (result?.reading == null) "no reading" else "not checked yet"
    NozzleStatus.OK -> "$percent, within limits"
    NozzleStatus.LOW -> "$percent, too low"
    NozzleStatus.HIGH -> "$percent, too high"
}
