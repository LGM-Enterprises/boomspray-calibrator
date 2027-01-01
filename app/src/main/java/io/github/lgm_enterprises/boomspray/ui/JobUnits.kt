package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs

/** As many decimals as a box has room for, so a number that was typed comes back unchanged. */
private const val TYPED_DECIMALS = 7

/** Allows for the tiny errors of converting a number there and back. */
private const val NOISE = 1e-14

/** Digits kept in a converted number under 1, so a small dose never becomes 0. */
private val SMALL = MathContext(3, RoundingMode.HALF_UP)

/** A metric [value] for an input box: as it was typed if it was typed in these units, or else rounded. */
fun Measure.boxNumber(value: Double?, system: UnitSystem): String {
    val shown = fromMetric(value ?: return "", system)
    val typed = BigDecimal(shown).setScale(TYPED_DECIMALS, RoundingMode.HALF_UP).toDouble()
    return when {
        abs(typed - shown) <= NOISE * maxOf(1.0, abs(shown)) -> formatInput(typed)
        abs(shown) < 1 -> formatInput(BigDecimal(shown).round(SMALL).toDouble())
        else -> roundedInput(shown, unit(system).decimals)
    }
}

/**
 * The metric value of a box showing [text]. [exact] is the unrounded value the box was filled from, if any.
 * It is used while the box still shows it, so changing units never alters a job.
 */
fun Measure.metricValue(text: String, exact: Double?, system: UnitSystem): Double? {
    val typed = parseNonNegative(text) ?: return null
    return if (exact != null && boxNumber(exact, system) == text) exact else toMetric(typed, system)
}

/** Also takes it out of [JobForm.base], so the doses after it still match their unrounded numbers. */
fun JobForm.withoutAdditive(index: Int): JobForm = copy(
    additives = additives.filterIndexed { i, _ -> i != index },
    base = base?.let { job -> job.copy(additives = job.additives.filterIndexed { i, _ -> i != index }) },
)

/** The same job in other units. A box without a usable number is left as typed. */
fun JobForm.inSystem(new: UnitSystem): JobForm {
    if (new == system) return this
    val job = toJob()
    val shown = { measure: Measure, value: Double?, text: String ->
        if (value == null) text else measure.boxNumber(value, new)
    }
    return copy(
        system = new,
        base = job,
        readings = readings.mapIndexed { i, text -> shown(Measure.READING, job.readings[i], text) },
        setup = setup.mapValues { (field, text) ->
            field.measure?.let { shown(it, field.valueIn(job.setup), text) } ?: text
        },
        additives = additives.mapIndexed { i, a -> a.copy(ml = shown(Measure.DOSE, job.additives[i].mlPer100L, a.ml)) },
    )
}
