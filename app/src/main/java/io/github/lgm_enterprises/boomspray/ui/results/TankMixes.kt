package io.github.lgm_enterprises.boomspray.ui.results

import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.Format

/** The mix for each full tank, or null when the job doesn't fill one. */
fun fullTankMix(plan: TankPlan, result: CalcResult, system: UnitSystem): TankMix? {
    if (plan.fullTanks == 0) return null
    val additives = result.dosedAdditives.map { MixLine(it.name, Format.amount(Measure.READING, it.perFullTankMl, system)) }
    return TankMix(
        title = if (plan.fullTanks == 1) "Full tank" else "Full tanks",
        note = "Mix ${plan.fullTanks} of these, ${Format.tankVolume(plan.fullTankL, system)} each",
        lines = mixLines(result.fullTankWaterL, plan.herbicidePerTankL, system) + additives,
    )
}

/** The mix for what is left after the full tanks, or null when nothing is. */
fun partTankMix(plan: TankPlan, result: CalcResult, system: UnitSystem): TankMix? {
    if (plan.finalTankL <= 0) return null
    val additives = result.dosedAdditives.map { MixLine(it.name, Format.amount(Measure.READING, it.finalTankMl, system)) }
    return TankMix(
        title = if (plan.fullTanks == 0) "Part tank" else "Final part tank",
        note = "${Format.tankVolume(plan.finalTankL, system)} in total",
        lines = mixLines(result.finalTankWaterL, plan.finalHerbicideL, system) + additives,
    )
}

private fun mixLines(waterL: Double?, herbicideL: Double, system: UnitSystem): List<MixLine> =
    listOf(
        MixLine("Water", Format.waterAmount(waterL, system), main = true),
        MixLine("Herbicide", Format.herbicideAmount(herbicideL, system), main = true),
    )
