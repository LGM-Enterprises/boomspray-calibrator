package io.github.lgm_enterprises.boomspray.ui.share

import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.pressureText

/** The units a summary is written in. */
data class ShareUnits(val system: UnitSystem = UnitSystem.METRIC, val pressure: PressureUnit = system.pressure)

/** Builds a plain-text summary of a job's results for sharing. */
object ShareFormatter {

    fun format(jobName: String, result: CalcResult?, units: ShareUnits = ShareUnits()): String = buildString {
        appendLine("Boomspray calibration: $jobName")
        val nozzles = result?.nozzles
        if (nozzles?.totalMlMin == null) {
            appendLine("No nozzle readings entered yet.")
            return@buildString
        }
        appendNozzles(nozzles, units)
        result.plan?.let { appendPlan(it, result, units.system) }
        appendBoom(result, units.system)
    }.trimEnd()

    private fun StringBuilder.appendNozzles(s: NozzleSummary, units: ShareUnits) {
        appendLine()
        appendLine("Nozzles tested: ${s.tested}")
        if (s.ratedMlMin == null) {
            appendLine("Not checked against rated flow: nozzle size or pressure not entered.")
            return
        }
        val spec = "size ${s.spec.size?.code} at ${pressureText(s.spec.pressureBar ?: 0.0, units.pressure)}"
        val flow = { mlMin: Double? -> Format.nozzleFlow(mlMin, units.system) }
        appendLine("Rated flow: ${flow(s.ratedMlMin)} ($spec)")
        appendLine("Limits: ${flow(s.lowerLimit).value} to ${flow(s.upperLimit)}")
        val percent = s.spec.limit.percent
        val outside = s.outside
        if (outside.isEmpty()) {
            appendLine("All tested nozzles within +/-$percent% of rated flow.")
        } else {
            appendLine("Outside +/-$percent% of rated flow: " + outside.joinToString { "Nozzle ${it.number} (${Format.percent(it.ratio)})" })
        }
    }

    private fun StringBuilder.appendBoom(result: CalcResult, system: UnitSystem) {
        result.boomHeight?.let { height ->
            appendLine()
            appendLine("Boom height above target: calculated minimum ${BoomText.height(height.minimumM, system)}")
            height.publishedM?.let { appendLine("${BoomText.publishedLabel(height)}: ${BoomText.height(it, system)}") }
        }
        val droplets = result.droplets ?: return
        val nozzle = droplets.spec.nozzle ?: return
        val minimum = droplets.spec.labelMinimum ?: return
        appendLine()
        appendLine("Droplet size: ${nozzle.label}. Label minimum: ${minimum.label}.")
        appendLine(BoomText.dropletVerdict(droplets))
    }

    private fun StringBuilder.appendPlan(plan: TankPlan, result: CalcResult, system: UnitSystem) {
        val additives = result.dosedAdditives
        appendLine()
        appendLine("Spray rate: ${Format.amount(Measure.SPRAY_RATE, plan.sprayRateLHa, system)}")
        if (result.mixImpossible) {
            appendLine("WARNING: the herbicide and additives come to more than the spray rate, so no mix is possible.")
            return
        }
        val water = { litres: Double? -> Format.water(litres, system) }
        val herbicide = { litres: Double -> Format.herbicide(litres, system) }
        appendLine("Total water: ${water(result.totalWaterL)}. Total herbicide: ${herbicide(plan.totalHerbicideL)}")
        if (plan.fullTanks > 0) {
            appendLine()
            appendLine("Each full tank (x${plan.fullTanks}):")
            appendLine("  Water ${water(result.fullTankWaterL)}, herbicide ${herbicide(plan.herbicidePerTankL)}")
            additives.forEach { appendLine("  ${it.name} ${Format.amount(Measure.READING, it.perFullTankMl, system)}") }
        }
        if (plan.finalTankL > 0) {
            appendLine()
            appendLine("Final part tank:")
            appendLine("  Water ${water(result.finalTankWaterL)}, herbicide ${herbicide(plan.finalHerbicideL)}")
            additives.forEach { appendLine("  ${it.name} ${Format.amount(Measure.READING, it.finalTankMl, system)}") }
        }
    }
}
