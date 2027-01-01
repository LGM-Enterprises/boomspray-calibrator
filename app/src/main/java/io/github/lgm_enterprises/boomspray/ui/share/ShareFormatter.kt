package io.github.lgm_enterprises.boomspray.ui.share

import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.pressureText

/** Builds a plain-text summary of a job's results for sharing. */
object ShareFormatter {

    fun format(jobName: String, result: CalcResult?, unit: PressureUnit = PressureUnit.BAR): String = buildString {
        appendLine("Boomspray calibration: $jobName")
        val nozzles = result?.nozzles
        if (nozzles?.totalMlMin == null) {
            appendLine("No nozzle readings entered yet.")
            return@buildString
        }
        appendNozzles(nozzles, unit)
        result.plan?.let { appendPlan(it, result) }
        appendBoom(result)
    }.trimEnd()

    private fun StringBuilder.appendNozzles(s: NozzleSummary, unit: PressureUnit) {
        appendLine()
        appendLine("Nozzles tested: ${s.tested}")
        if (s.ratedMlMin == null) {
            appendLine("Not checked against rated flow: nozzle size or pressure not entered.")
            return
        }
        val spec = "size ${s.spec.size?.code} at ${pressureText(s.spec.pressureBar ?: 0.0, unit)}"
        appendLine("Rated flow: ${Format.litresPerMin(s.ratedMlMin, 2)} L/min ($spec)")
        appendLine("Limits: ${Format.litresPerMin(s.lowerLimit, 2)} to ${Format.litresPerMin(s.upperLimit, 2)} L/min")
        val percent = s.spec.limit.percent
        val outside = s.outside
        if (outside.isEmpty()) {
            appendLine("All tested nozzles within +/-$percent% of rated flow.")
        } else {
            appendLine("Outside +/-$percent% of rated flow: " + outside.joinToString { "Nozzle ${it.number} (${Format.percent(it.ratio)})" })
        }
    }

    private fun StringBuilder.appendBoom(result: CalcResult) {
        result.boomHeight?.let { height ->
            appendLine()
            appendLine("Boom height above target: calculated minimum ${BoomText.cm(height.minimumM)}")
            height.publishedM?.let { appendLine("${BoomText.publishedLabel(height)}: ${BoomText.cm(it)}") }
        }
        val droplets = result.droplets ?: return
        val nozzle = droplets.spec.nozzle ?: return
        val minimum = droplets.spec.labelMinimum ?: return
        appendLine()
        appendLine("Droplet size: ${nozzle.label}. Label minimum: ${minimum.label}.")
        appendLine(BoomText.dropletVerdict(droplets))
    }

    private fun StringBuilder.appendPlan(plan: TankPlan, result: CalcResult) {
        val additives = result.dosedAdditives
        appendLine()
        appendLine("Spray rate: ${Format.num(plan.sprayRateLHa, 1)} L/ha")
        if (plan.ratesConflict) {
            appendLine("WARNING: chemical rate is higher than the spray rate, so no mix is possible.")
            return
        }
        appendLine("Total water: ${Format.water(plan.totalWaterL)}. Total herbicide: ${Format.herbicide(plan.totalHerbicideL)}")
        if (plan.fullTanks > 0) {
            appendLine()
            appendLine("Each full tank (x${plan.fullTanks}):")
            appendLine("  Water ${Format.water(plan.waterPerTankL)}, herbicide ${Format.herbicide(plan.herbicidePerTankL)}")
            additives.forEach { appendLine("  ${it.name} ${Format.num(it.perFullTankMl, 0)} ml") }
        }
        if (plan.finalTankL > 0) {
            appendLine()
            appendLine("Final part tank:")
            appendLine("  Water ${Format.water(plan.finalWaterL)}, herbicide ${Format.herbicide(plan.finalHerbicideL)}")
            additives.forEach { appendLine("  ${it.name} ${Format.num(it.finalTankMl, 0)} ml") }
        }
    }
}
