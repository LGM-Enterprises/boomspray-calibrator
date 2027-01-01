package io.github.lgm_enterprises.boomspray.domain.model

private const val L_PER_GALLON = 3.785411784
private const val ML_PER_FL_OZ = 29.5735295625
private const val HA_PER_ACRE = 0.40468564224

/** A label and how many decimals to show. */
data class MeasureUnit(val label: String, val decimals: Int)

/**
 * Something measured in one unit in metric and another in US units. Pressure and area have units of their own.
 * Gallons and fluid ounces are US ones. [metricPerUs] is the size of one US unit in the metric one.
 */
enum class Measure(private val metric: MeasureUnit, private val us: MeasureUnit, private val metricPerUs: Double) {
    TANK(MeasureUnit("L", 1), MeasureUnit("gal", 1), L_PER_GALLON),
    WIDTH(MeasureUnit("m", 2), MeasureUnit("ft", 2), 0.3048),
    SPEED(MeasureUnit("km/h", 1), MeasureUnit("mph", 1), 1.609344),
    CHEM_RATE(MeasureUnit("L/ha", 3), MeasureUnit("fl oz/ac", 2), ML_PER_FL_OZ / 1000 / HA_PER_ACRE),
    SPRAY_RATE(MeasureUnit("L/ha", 1), MeasureUnit("gal/ac", 1), L_PER_GALLON / HA_PER_ACRE),
    FLOW(MeasureUnit("L/min", 2), MeasureUnit("gal/min", 3), L_PER_GALLON),
    READING(MeasureUnit("ml", 0), MeasureUnit("fl oz", 1), ML_PER_FL_OZ),
    /** Per 100 L, or per 100 gallons. */
    DOSE(MeasureUnit("ml", 1), MeasureUnit("fl oz", 2), ML_PER_FL_OZ / L_PER_GALLON),
    HEIGHT(MeasureUnit("cm", 0), MeasureUnit("in", 1), 2.54),
    ;

    fun unit(system: UnitSystem): MeasureUnit = if (system == UnitSystem.US) us else metric

    fun fromMetric(value: Double, system: UnitSystem): Double = if (system == UnitSystem.US) value / metricPerUs else value

    fun toMetric(value: Double, system: UnitSystem): Double = if (system == UnitSystem.US) value * metricPerUs else value
}
