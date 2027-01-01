package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs

/** A number ready for display, kept apart from its unit so the two can be lined up. */
data class Amount(val value: String, val unit: String) {
    override fun toString(): String = if (unit.isEmpty()) value else "$value $unit"
}

/** Number formatting for display. */
object Format {
    private const val ML_PER_L = 1000

    /** As many as herbicide has, so the amounts in a tank add up to its capacity. */
    private const val WATER_DECIMALS = 2

    fun num(value: Double?, decimals: Int): String =
        value?.let { String.format(Locale.getDefault(), "%,.${decimals}f", it) } ?: "-"

    /** A metric [value] in the units of [system], with the usual decimals for what it measures. */
    fun amount(measure: Measure, value: Double?, system: UnitSystem, decimals: Int = measure.unit(system).decimals): Amount =
        if (value == null) Amount("-", "")
        else Amount(num(measure.fromMetric(value, system), decimals), measure.unit(system).label)

    /** Herbicide amount with its unit. Under 1 L or 1 gallon it is in ml or fl oz, so small doses aren't rounded away. */
    fun herbicideAmount(litres: Double?, system: UnitSystem = UnitSystem.METRIC): Amount = when {
        litres == null -> Amount("-", "")
        abs(Measure.TANK.fromMetric(litres, system)) < 1 -> amount(Measure.READING, litres * ML_PER_L, system)
        else -> amount(Measure.TANK, litres, system, decimals = 2)
    }

    fun herbicide(litres: Double?, system: UnitSystem = UnitSystem.METRIC): String =
        herbicideAmount(litres, system).toString()

    /** Water to a hundredth of a litre or gallon, without zeros on the end. */
    fun waterAmount(litres: Double?, system: UnitSystem = UnitSystem.METRIC): Amount {
        val exact = litres?.let { Measure.TANK.fromMetric(it, system).toBigDecimal() }
        val decimals = exact?.setScale(WATER_DECIMALS, RoundingMode.HALF_UP)?.stripTrailingZeros()?.scale()?.coerceAtLeast(0) ?: 0
        return amount(Measure.TANK, litres, system, decimals)
    }

    fun water(litres: Double?, system: UnitSystem = UnitSystem.METRIC): String = waterAmount(litres, system).toString()

    /** One nozzle's flow, kept in ml/min and shown in L/min or gal/min. */
    fun nozzleFlow(mlMin: Double?, system: UnitSystem): Amount = amount(Measure.FLOW, mlMin?.div(ML_PER_L), system)

    /** The average nozzle's flow, in the units readings are typed in. */
    fun averageFlow(mlMin: Double?, system: UnitSystem): Amount =
        amount(Measure.READING, mlMin, system).let { if (mlMin == null) it else it.copy(unit = "${it.unit}/min") }

    /** The whole boom's flow, which needs one decimal fewer. */
    fun boomFlow(mlMin: Double?, system: UnitSystem): Amount =
        amount(Measure.FLOW, mlMin?.div(ML_PER_L), system, Measure.FLOW.unit(system).decimals - 1)

    fun percent(ratio: Double?): String =
        ratio?.let { String.format(Locale.getDefault(), "%.0f%%", it * 100) } ?: ""
}
