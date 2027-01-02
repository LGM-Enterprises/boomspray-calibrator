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

    /** Water to a tenth of a litre or gallon, shown with two decimals to line up with the herbicide: "396.90 L". */
    fun waterAmount(litres: Double?, system: UnitSystem = UnitSystem.METRIC): Amount {
        val unit = Measure.TANK.unit(system).label
        val tenths = litres?.let { Measure.TANK.fromMetric(it, system).toBigDecimal().setScale(1, RoundingMode.HALF_UP) }
        return if (tenths == null) Amount("-", "") else Amount(num(tenths.toDouble(), decimals = 2), unit)
    }

    /** A whole tank's volume, to a hundredth of a litre or gallon and without zeros on the end: "3,000 L". */
    fun tankVolume(litres: Double, system: UnitSystem): String = trimmed(litres, system).toString()

    /** An additive's amount: in ml or fl oz, or from 1 L or 1 gallon in those, such as "1.6 L" for 1,598 ml. */
    fun additiveAmount(ml: Double?, system: UnitSystem): Amount {
        val litres = ml?.div(ML_PER_L)
        return if (litres == null || Measure.TANK.fromMetric(litres, system) < 1) amount(Measure.READING, ml, system)
        else trimmed(litres, system)
    }

    private fun trimmed(litres: Double, system: UnitSystem): Amount {
        val shown = Measure.TANK.fromMetric(litres, system).toBigDecimal().setScale(2, RoundingMode.HALF_UP)
        return amount(Measure.TANK, litres, system, shown.stripTrailingZeros().scale().coerceAtLeast(0))
    }

    private val NUMBER_WORDS =
        listOf("one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve")

    /** "three" up to twelve, then "13". */
    fun countWord(count: Int): String = NUMBER_WORDS.getOrNull(count - 1) ?: num(count.toDouble(), decimals = 0)

    fun water(litres: Double?, system: UnitSystem = UnitSystem.METRIC): String = waterAmount(litres, system).toString()

    /** One nozzle's flow, kept in ml/min and shown in L/min or gal/min. */
    fun nozzleFlow(mlMin: Double?, system: UnitSystem): Amount = amount(Measure.FLOW, mlMin?.div(ML_PER_L), system)

    /** One nozzle's flow in the units readings are typed in, to compare with them. */
    fun readingFlow(mlMin: Double?, system: UnitSystem): Amount =
        amount(Measure.READING, mlMin, system).let { if (mlMin == null) it else it.copy(unit = "${it.unit}/min") }

    /** The whole boom's flow, which needs one decimal fewer. */
    fun boomFlow(mlMin: Double?, system: UnitSystem): Amount =
        amount(Measure.FLOW, mlMin?.div(ML_PER_L), system, Measure.FLOW.unit(system).decimals - 1)

    fun percent(ratio: Double?): String =
        ratio?.let { String.format(Locale.getDefault(), "%.0f%%", it * 100) } ?: ""
}
