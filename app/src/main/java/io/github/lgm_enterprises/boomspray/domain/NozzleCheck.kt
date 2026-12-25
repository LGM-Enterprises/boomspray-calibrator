package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary

/**
 * Nozzle evenness check. Mirrors rows 3 to 12 of the v1.2 spreadsheet, except the limit:
 * the spreadsheet allows 10% either side of the average, the GRDC manual (section 8.4) allows 5%.
 */
object NozzleCheck {
    /** How far a nozzle may be from the average, in percent. */
    const val LIMIT_PERCENT = 5

    private const val LOW_RATIO = (100 - LIMIT_PERCENT) / 100.0
    private const val HIGH_RATIO = (100 + LIMIT_PERCENT) / 100.0

    fun summarize(readings: List<Double?>): NozzleSummary {
        val present = readings.filterNotNull()
        val total = present.sum().takeIf { present.isNotEmpty() && it != 0.0 }
        val average = total?.div(present.size)
        return NozzleSummary(
            tested = present.size,
            totalMlMin = total,
            averageMlMin = average,
            upperLimit = average?.let { it * HIGH_RATIO },
            lowerLimit = average?.let { it * LOW_RATIO },
            nozzles = readings.mapIndexed { i, r -> nozzleResult(i + 1, r, average) },
        )
    }

    fun status(ratio: Double?): NozzleStatus = when {
        ratio == null -> NozzleStatus.BLANK
        ratio < LOW_RATIO -> NozzleStatus.LOW
        ratio > HIGH_RATIO -> NozzleStatus.HIGH
        else -> NozzleStatus.OK
    }

    private fun nozzleResult(number: Int, reading: Double?, average: Double?): NozzleResult {
        val ratio = if (reading != null && average != null) reading / average else null
        return NozzleResult(number, reading, ratio, status(ratio))
    }
}
