package io.github.lgm_enterprises.boomspray.ui.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.common.FixButton
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.WarningCard
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth
import io.github.lgm_enterprises.boomspray.ui.nozzles.nozzleProblemTitle
import io.github.lgm_enterprises.boomspray.ui.progress.Step

/** Tab 3: warnings, paddock totals, then tank mixes. [onFix] opens the step where a problem can be fixed. */
@Composable
fun ResultsTab(result: CalcResult, onFix: (Step) -> Unit, modifier: Modifier = Modifier) {
    val plan = result.plan ?: return NoResults(modifier)
    val system = LocalUnitSystem.current
    LazyColumn(
        modifier = modifier.fillMaxHeight().readableWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // The amounts would include negative water, so show only what to fix.
        if (result.mixImpossible) {
            item { ConflictWarning(plan.sprayRateLHa) { onFix(Step.SETUP) } }
            return@LazyColumn
        }
        item { LabelReminder() }
        nozzleProblemTitle(result.nozzles)?.let {
            item { WarningCard(it, trailing = { FixButton { onFix(Step.NOZZLES) } }) }
        }
        BoomText.dropletWarning(result.droplets)?.let {
            item { WarningCard(it, trailing = { FixButton { onFix(Step.SETUP) } }) }
        }
        item { TotalsCard(plan, result) }
        fullTankMix(plan, result, system)?.let { item { MixCard(it, primary = true) } }
        partTankMix(plan, result, system)?.let { item { MixCard(it, primary = plan.fullTanks == 0) } }
    }
}

/** Shown only if the values entered can't produce a tank plan. */
@Composable
private fun NoResults(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(24.dp)) {
        Text(
            "Results can't be worked out from these values. Check the nozzle readings and setup.",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/** Shown above every tank mix, so it is seen before the amounts are used. */
@Composable
private fun LabelReminder() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(Icons.Outlined.Info, contentDescription = null)
        Text(
            "Check amounts against the product label before spraying.",
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun ConflictWarning(sprayRateLHa: Double, onFix: () -> Unit) {
    val rate = Format.amount(Measure.SPRAY_RATE, sprayRateLHa, LocalUnitSystem.current)
    WarningCard("This mix isn't possible", trailing = { FixButton(onFix) }) {
        Text(
            "The herbicide and additives come to more than the spray rate of $rate. " +
                "Check the chemical rate, additives, speed, spray width and nozzle readings.",
        )
    }
}
