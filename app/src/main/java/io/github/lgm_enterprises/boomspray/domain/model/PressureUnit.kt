package io.github.lgm_enterprises.boomspray.domain.model

/** Units a pressure can be typed and shown in. Jobs always store bar. */
enum class PressureUnit(val label: String, private val perBar: Double) {
    BAR("bar", 1.0),
    KPA("kPa", 100.0),
    PSI("psi", 14.503774),
    ;

    fun fromBar(bar: Double): Double = bar * perBar

    fun toBar(value: Double): Double = value / perBar

    /** The unit after this one, going back to the first after the last. */
    fun next(): PressureUnit = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromLabel(label: String?): PressureUnit = entries.firstOrNull { it.label == label } ?: BAR
    }
}
