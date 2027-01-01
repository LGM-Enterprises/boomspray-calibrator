package io.github.lgm_enterprises.boomspray.ui.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.AdditiveAmounts
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.common.ValueRow
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth
import io.github.lgm_enterprises.boomspray.ui.nozzles.outsideNozzlesText

/** Tab 3: tank mixes first, then spray rate and paddock totals. */
@Composable
fun ResultsTab(result: CalcResult?, modifier: Modifier = Modifier) {
    val plan = result?.plan
    if (result == null || plan == null) {
        NoResults(modifier)
        return
    }
    val additives = result.dosedAdditives
    LazyColumn(
        modifier = modifier.fillMaxHeight().readableWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // The amounts would include negative water, so show only what to fix.
        if (plan.ratesConflict) {
            item { ConflictWarning(plan.sprayRateLHa) }
            return@LazyColumn
        }
        item { LabelReminder() }
        outsideNozzlesText(result.nozzles)?.let { item { WarningCard("$it See the Nozzles tab.") } }
        BoomText.dropletWarning(result.droplets)?.let { item { WarningCard(it) } }
        if (plan.fullTanks > 0) {
            item { MixCard("Mix for each full tank (x${plan.fullTanks})", fullTankMix(plan, additives), primary = true) }
        }
        if (plan.finalTankL > 0) {
            val title = if (plan.fullTanks == 0) "Mix for a part tank" else "Final part tank"
            item { MixCard(title, finalTankMix(plan, additives), primary = plan.fullTanks == 0) }
        }
        item { TotalsCard(plan) }
        item { BoomCard(result) }
    }
}

private fun fullTankMix(plan: TankPlan, additives: List<AdditiveAmounts>) =
    TankMix(plan.waterPerTankL, plan.herbicidePerTankL, additives.map { it.name to it.perFullTankMl })

private fun finalTankMix(plan: TankPlan, additives: List<AdditiveAmounts>) =
    TankMix(plan.finalWaterL, plan.finalHerbicideL, additives.map { it.name to it.finalTankMl })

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
    Text(
        "Always check these amounts against the product label before spraying.",
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun ConflictWarning(sprayRateLHa: Double) {
    WarningCard(
        "This mix isn't possible. The chemical rate is higher than the spray rate of " +
            "${Format.num(sprayRateLHa, 1)} L/ha. Check the chemical rate, speed, spray width and nozzle readings.",
    )
}

@Composable
private fun WarningCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Text(text, modifier = Modifier.padding(16.dp))
    }
}

@Composable
private fun TotalsCard(plan: TankPlan) {
    SectionCard("Spray rate and paddock totals") {
        ValueRow("Spray application rate", Format.num(plan.sprayRateLHa, 1), "L/ha")
        ValueRow("Total water", Format.num(plan.totalWaterL, 1), "L")
        ValueRow("Total herbicide", Format.herbicide(plan.totalHerbicideL))
        ValueRow("Full tanks", plan.fullTanks.toString())
    }
}
