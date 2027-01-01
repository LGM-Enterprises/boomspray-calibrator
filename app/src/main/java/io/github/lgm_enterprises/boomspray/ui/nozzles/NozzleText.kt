package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.pressureText
import kotlin.math.abs
import kotlin.math.roundToInt

/** Stands for the size's colour dot in [nozzleSetupTitle]. */
const val DOT_MARK = "●"

/** "24 nozzles, size ● 03 at 43.5 psi", leaving out what hasn't been entered. */
fun nozzleSetupTitle(count: Int, spec: NozzleSpec, unit: PressureUnit = PressureUnit.BAR): String {
    val nozzles = if (count == 1) "1 nozzle" else "$count nozzles"
    val size = spec.size?.let { ", size $DOT_MARK ${it.code}" }.orEmpty()
    val pressure = spec.pressureBar?.let { " at ${pressureText(it, unit)}" }.orEmpty()
    return nozzles + size + pressure
}

/** "Rated flow per nozzle: 0.79 L/min", or null until the size and pressure are entered. */
fun nozzleRatedText(summary: NozzleSummary, system: UnitSystem): String? =
    summary.ratedMlMin?.let { "Rated flow per nozzle: ${Format.nozzleFlow(it, system)}" }

/** The range a good reading falls in, or what to add to get one. */
fun nozzleRangeText(summary: NozzleSummary, system: UnitSystem): String {
    if (summary.ratedMlMin == null) return "Add the nozzle size and pressure to check readings"
    val lowest = Format.amount(Measure.READING, summary.lowerLimit, system).value
    val range = "$lowest to ${Format.amount(Measure.READING, summary.upperLimit, system)}"
    return "Tolerances (±${summary.spec.limit.percent}%): $range"
}

/** "12% low" or "9% high". Uses the percentage as shown beside the reading, so the two always add up. */
fun nozzleVerdict(result: NozzleResult): String? {
    val off = result.ratio?.let { abs((it * 100).roundToInt() - 100) } ?: return null
    return when (result.status) {
        NozzleStatus.LOW -> "$off% low"
        NozzleStatus.HIGH -> "$off% high"
        NozzleStatus.OK, NozzleStatus.BLANK -> null
    }
}

/** "Nozzle 7 is 12% low" or "3 nozzles are outside the ±5% limit", or null when none are. */
fun nozzleProblemTitle(summary: NozzleSummary): String? = when (summary.outsideCount) {
    0 -> null
    1 -> summary.outside.single().let { "Nozzle ${it.number} is ${nozzleVerdict(it)}" }
    else -> "${summary.outsideCount} nozzles are outside the ±${summary.spec.limit.percent}% limit"
}

/** "All within limit", "1 low" or "1 low, 2 high", or null before there is anything to check. */
fun nozzleTally(summary: NozzleSummary): String? {
    if (summary.ratedMlMin == null || summary.tested == 0) return null
    val low = summary.nozzles.count { it.status == NozzleStatus.LOW }
    val high = summary.nozzles.count { it.status == NozzleStatus.HIGH }
    val parts = listOfNotNull("$low low".takeIf { low > 0 }, "$high high".takeIf { high > 0 })
    return parts.joinToString().ifEmpty { "All within limit" }
}
