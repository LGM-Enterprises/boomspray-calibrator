package io.github.lgm_enterprises.boomspray.ui.share

import io.github.lgm_enterprises.boomspray.domain.NozzleCheck
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.ui.Format

/** Builds a plain-text summary of a job's results for sharing. */
object ShareFormatter {

    fun format(jobName: String, result: CalcResult?): String = buildString {
        appendLine("Boomspray calibration: $jobName")
        val nozzles = result?.nozzles
        if (nozzles?.averageMlMin == null) {
            appendLine("No nozzle readings entered yet.")
            return@buildString
        }
        appendNozzles(nozzles)
        val plan = result.plan ?: return@buildString
        appendPlan(plan, result)
    }.trimEnd()

    private fun StringBuilder.appendNozzles(s: NozzleSummary) {
        appendLine()
        appendLine("Nozzles tested: ${s.tested}")
        appendLine("Average: ${Format.num(s.averageMlMin, 1)} ml/min (limits ${Format.num(s.lowerLimit, 1)} to ${Format.num(s.upperLimit, 1)})")
        val outside = s.nozzles.filter { it.status == NozzleStatus.LOW || it.status == NozzleStatus.HIGH }
        if (outside.isEmpty()) {
            appendLine("All tested nozzles within +/-${NozzleCheck.LIMIT_PERCENT}%.")
        } else {
            appendLine("Outside +/-${NozzleCheck.LIMIT_PERCENT}%: " + outside.joinToString { "Nozzle ${it.number} (${Format.percent(it.ratio)})" })
        }
    }

    private fun StringBuilder.appendPlan(plan: TankPlan, result: CalcResult) {
        val additives = result.additives.filter { it.name.isNotBlank() && it.perFullTankMl != null }
        appendLine()
        appendLine("Spray rate: ${Format.num(plan.sprayRateLHa, 1)} L/ha")
        if (plan.ratesConflict) appendLine("WARNING: chemical rate is higher than the spray rate.")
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
