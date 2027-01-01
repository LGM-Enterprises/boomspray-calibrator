package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.NozzleLimit
import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary

/**
 * Compares each reading with the rated flow for the nozzle's size and pressure.
 * The v1.2 spreadsheet compares with the boom's average instead, which misses a boom where
 * every nozzle is equally worn.
 */
object NozzleCheck {

    fun summarize(readings: List<Double?>, spec: NozzleSpec): NozzleSummary {
        val present = readings.filterNotNull()
        val rated = NozzleChart.ratedMlMin(spec)
        return NozzleSummary(
            tested = present.size,
            totalMlMin = present.sum().takeIf { it > 0 },
            spec = spec,
            ratedMlMin = rated,
            upperLimit = rated?.let { it * highRatio(spec.limit) },
            lowerLimit = rated?.let { it * lowRatio(spec.limit) },
            nozzles = readings.mapIndexed { i, r -> nozzleResult(i + 1, r, rated, spec.limit) },
        )
    }

    fun status(ratio: Double?, limit: NozzleLimit): NozzleStatus = when {
        ratio == null -> NozzleStatus.BLANK
        ratio < lowRatio(limit) -> NozzleStatus.LOW
        ratio > highRatio(limit) -> NozzleStatus.HIGH
        else -> NozzleStatus.OK
    }

    private fun lowRatio(limit: NozzleLimit): Double = (100 - limit.percent) / 100.0

    private fun highRatio(limit: NozzleLimit): Double = (100 + limit.percent) / 100.0

    private fun nozzleResult(number: Int, reading: Double?, rated: Double?, limit: NozzleLimit): NozzleResult {
        val ratio = if (reading != null && rated != null) reading / rated else null
        return NozzleResult(number, reading, ratio, status(ratio, limit))
    }
}
