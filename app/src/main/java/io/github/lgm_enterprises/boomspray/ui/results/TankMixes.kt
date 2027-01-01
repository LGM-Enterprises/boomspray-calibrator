package io.github.lgm_enterprises.boomspray.ui.results

import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.ui.Amount
import io.github.lgm_enterprises.boomspray.ui.Format

/** The mix for each full tank, or null when the job doesn't fill one. */
fun fullTankMix(plan: TankPlan, result: CalcResult): TankMix? {
    if (plan.fullTanks == 0) return null
    val additives = result.dosedAdditives.map { it.name to it.perFullTankMl }
    return TankMix(
        title = "Full tank",
        note = "Mix ${plan.fullTanks} of these",
        lines = mixLines(plan.waterPerTankL, plan.herbicidePerTankL, additives),
    )
}

/** The mix for what is left after the full tanks, or null when nothing is. */
fun partTankMix(plan: TankPlan, result: CalcResult): TankMix? {
    if (plan.finalTankL <= 0) return null
    val additives = result.dosedAdditives.map { it.name to it.finalTankMl }
    return TankMix(
        title = if (plan.fullTanks == 0) "Part tank" else "Final part tank",
        note = "${Format.water(plan.finalTankL)} in total",
        lines = mixLines(plan.finalWaterL, plan.finalHerbicideL, additives),
    )
}

private fun mixLines(waterL: Double, herbicideL: Double, additivesMl: List<Pair<String, Double?>>): List<MixLine> =
    listOf(
        MixLine("Water", Format.waterAmount(waterL), main = true),
        MixLine("Herbicide", Format.herbicideAmount(herbicideL), main = true),
    ) + additivesMl.map { (name, ml) -> MixLine(name, Amount(Format.num(ml, 0), "ml")) }
