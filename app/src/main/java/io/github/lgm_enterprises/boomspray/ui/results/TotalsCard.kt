package io.github.lgm_enterprises.boomspray.ui.results

import androidx.compose.runtime.Composable
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.common.ValueRow

/** Totals for the job, with the boom height and droplet check when they have been filled in. */
@Composable
fun TotalsCard(plan: TankPlan, result: CalcResult) {
    SectionCard("Paddock totals") {
        ValueRow("Spray rate", Format.num(plan.sprayRateLHa, 1), "L/ha")
        ValueRow("Water", Format.water(plan.totalWaterL))
        ValueRow("Herbicide", Format.herbicide(plan.totalHerbicideL))
        result.boomHeight?.let { height ->
            val published = height.publishedM
            val label = when {
                published == null -> "Calculated minimum boom height"
                height.spec.pwm -> "GRDC minimum boom height for PWM"
                else -> "Usual boom height (GRDC)"
            }
            ValueRow(label, BoomText.cm(published ?: height.minimumM))
        }
        if (result.droplets?.status == DropletStatus.MEETS_LABEL) ValueRow("Droplet size", "Meets label")
    }
}
