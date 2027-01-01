package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.common.ValueRow
import io.github.lgm_enterprises.boomspray.ui.common.WarningCard
import io.github.lgm_enterprises.boomspray.ui.theme.statusColors

/** Most problem nozzles to name in the card before "and 3 more". */
private const val MAX_LISTED = 5

/** Names the nozzles outside the limit once all are entered, with a button to test the first again. */
@Composable
fun ProblemCard(summary: NozzleSummary, onTest: (Int) -> Unit) {
    val title = nozzleProblemTitle(summary) ?: return
    val outside = summary.outside
    val focus = LocalFocusManager.current
    WarningCard(title) {
        if (outside.size > 1) {
            val more = outside.size - MAX_LISTED
            val names = outside.take(MAX_LISTED).joinToString("\n") { "Nozzle ${it.number}: ${nozzleVerdict(it)}" }
            Text(if (more > 0) "$names\nand $more more" else names)
        }
        val them = if (outside.size == 1) "it" else "them"
        Text("Clean or replace $them, then test $them again.")
        val colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onErrorContainer)
        OutlinedButton(
            onClick = {
                focus.clearFocus()
                onTest(outside.first().number - 1)
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            colors = colors,
        ) {
            Text("Test nozzle ${outside.first().number} again", fontWeight = FontWeight.Bold)
        }
    }
}

/** "6 of 24 entered" with a bar, and how the readings so far compare with the limit. */
@Composable
fun ProgressLine(form: JobForm, summary: NozzleSummary) {
    val entered = form.enteredReadings()
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
            Text("$entered of ${form.nozzleCount} entered", Modifier.weight(1f), fontWeight = FontWeight.Bold)
            nozzleTally(summary)?.let {
                Text(it, color = if (summary.outsideCount > 0) scheme.error else scheme.onSurfaceVariant)
            }
        }
        LinearProgressIndicator(
            progress = { entered.toFloat() / form.nozzleCount },
            modifier = Modifier.fillMaxWidth().heightIn(min = 8.dp),
            trackColor = scheme.outlineVariant,
        )
    }
}

/** The total and average flow, for anyone checking the sums. */
@Composable
fun FlowCard(summary: NozzleSummary) {
    if (summary.tested == 0) return
    SectionCard("Flow") {
        val system = LocalUnitSystem.current
        ValueRow("Total of all nozzles", Format.boomFlow(summary.totalMlMin, system).toString())
        ValueRow("Average across all nozzles", Format.averageFlow(summary.averageMlMin, system).toString())
    }
}

/** A quiet tick for a good reading. Low and high ones get a coloured label, so they stand out. */
@Composable
fun ReadingVerdict(result: NozzleResult?, invalid: Boolean) {
    val percent = Format.percent(result?.ratio)
    val scheme = MaterialTheme.colorScheme
    when (val status = result?.status ?: NozzleStatus.BLANK) {
        NozzleStatus.BLANK -> if (invalid) Text("Not a number", color = scheme.error)
        NozzleStatus.OK -> Row(
            Modifier.clearAndSetSemantics { contentDescription = "$percent, within limit" },
            Arrangement.spacedBy(8.dp),
            Alignment.CenterVertically,
        ) {
            Text(percent, color = scheme.onSurfaceVariant)
            Icon(Icons.Filled.Check, null, Modifier.size(20.dp), tint = scheme.primary)
        }
        NozzleStatus.LOW, NozzleStatus.HIGH -> {
            val (background, textColor) = statusColors(status)
            val word = if (status == NozzleStatus.LOW) "↓ Low" else "↑ High"
            Text(
                "$word $percent",
                modifier = Modifier
                    .background(background, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clearAndSetSemantics { contentDescription = "$percent, ${word.drop(2).lowercase()}" },
                color = textColor,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
