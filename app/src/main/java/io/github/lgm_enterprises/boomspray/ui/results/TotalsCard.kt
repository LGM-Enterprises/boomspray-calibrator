package io.github.lgm_enterprises.boomspray.ui.results

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.common.ValueRow
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/** Totals for the job, with the boom height and droplet check when they have been filled in. */
@Composable
fun TotalsCard(plan: TankPlan, result: CalcResult) {
    SectionCard("Paddock totals", Modifier.tutorialTarget(TutorialTarget.TOTALS)) {
        val system = LocalUnitSystem.current
        ValueRow("Spray rate", Format.amount(Measure.SPRAY_RATE, plan.sprayRateLHa, system).toString())
        ValueRow("Water", Format.water(result.totalWaterL, system))
        ValueRow("Herbicide", Format.herbicide(plan.totalHerbicideL, system))
        result.boomHeight?.let { height ->
            val published = height.publishedM
            val label = when {
                published == null -> "Boom height (min)"
                height.spec.pwm -> "GRDC minimum boom height for PWM"
                else -> "Usual boom height (GRDC)"
            }
            ValueRow(label, BoomText.height(published ?: height.minimumM, system))
        }
        if (result.droplets?.status == DropletStatus.MEETS_LABEL) ValueRow("Droplet size", "Acceptable")
    }
}
