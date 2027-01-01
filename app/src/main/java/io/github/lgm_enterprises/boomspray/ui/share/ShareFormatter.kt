package io.github.lgm_enterprises.boomspray.ui.share

import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.formatInput

/** Builds a plain-text summary of a job's results for sharing. */
object ShareFormatter {

    fun format(jobName: String, result: CalcResult?): String = buildString {
        appendLine("Boomspray calibration: $jobName")
        val nozzles = result?.nozzles
        if (nozzles?.totalMlMin == null) {
            appendLine("No nozzle readings entered yet.")
            return@buildString
        }
        appendNozzles(nozzles)
        result.plan?.let { appendPlan(it, result) }
        appendBoom(result)
    }.trimEnd()

    private fun StringBuilder.appendNozzles(s: NozzleSummary) {
        appendLine()
        appendLine("Nozzles tested: ${s.tested}")
        if (s.ratedMlMin == null) {
            appendLine("Not checked against rated flow: nozzle size or pressure not entered.")
            return
        }
        val spec = "size ${s.spec.size?.code} at ${formatInput(s.spec.pressureBar)} bar"
        appendLine("Rated flow: ${Format.num(s.ratedMlMin, 0)} ml/min ($spec)")
        appendLine("Limits: ${Format.num(s.lowerLimit, 0)} to ${Format.num(s.upperLimit, 0)} ml/min")
        val percent = s.spec.limit.percent
        val outside = s.nozzles.filter { it.status == NozzleStatus.LOW || it.status == NozzleStatus.HIGH }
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
        appendLine("Total water: ${Format.num(plan.totalWaterL, 1)} L. Total herbicide: ${Format.herbicide(plan.totalHerbicideL)}")
        if (plan.fullTanks > 0) {
            appendLine()
            appendLine("Each full tank (x${plan.fullTanks}):")
            appendLine("  Water ${Format.num(plan.waterPerTankL, 1)} L, herbicide ${Format.herbicide(plan.herbicidePerTankL)}")
            additives.forEach { appendLine("  ${it.name} ${Format.num(it.perFullTankMl, 0)} ml") }
        }
        if (plan.finalTankL > 0) {
            appendLine()
            appendLine("Final part tank:")
            appendLine("  Water ${Format.num(plan.finalWaterL, 1)} L, herbicide ${Format.herbicide(plan.finalHerbicideL)}")
            additives.forEach { appendLine("  ${it.name} ${Format.num(it.finalTankMl, 0)} ml") }
        }
    }
}
