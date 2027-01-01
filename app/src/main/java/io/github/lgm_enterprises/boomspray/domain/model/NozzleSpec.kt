package io.github.lgm_enterprises.boomspray.domain.model

/**
 * The nozzle sizes and colours in GRDC's Standard Nozzle Selection Guide (Oct 2024). [code] is the number
 * printed on the nozzle: its flow in tenths of a US gallon a minute at 40 psi.
 */
enum class NozzleSize(val code: String, val colour: String, val usGallonsPerMin: Double) {
    SIZE_01("01", "Orange", 0.1),
    SIZE_015("015", "Green", 0.15),
    SIZE_02("02", "Yellow", 0.2),
    SIZE_025("025", "Lilac", 0.25),
    SIZE_03("03", "Blue", 0.3),
    SIZE_04("04", "Red", 0.4),
    SIZE_05("05", "Brown", 0.5),
    ;

    companion object {
        fun fromCode(code: String?): NozzleSize? = entries.firstOrNull { it.code == code }
    }
}

/** How far a nozzle may be from its rated flow, in percent either side. */
enum class NozzleLimit(val percent: Int) {
    FIVE(5),
    TEN(10),
    ;

    companion object {
        val DEFAULT = FIVE

        fun fromPercent(percent: Int): NozzleLimit = entries.firstOrNull { it.percent == percent } ?: DEFAULT
    }
}

/** What the readings are checked against. Without a size and pressure there is no verdict. */
data class NozzleSpec(
    val size: NozzleSize? = null,
    val pressureBar: Double? = null,
    val limit: NozzleLimit = NozzleLimit.DEFAULT,
    /** Only used for the recommended pressure. */
    val type: NozzleType? = null,
    /** A make and model of that [type], if it was chosen from the list. */
    val model: NozzleModel? = null,
) {
    val pressureRange: PressureRange? get() = model?.range ?: type?.range
}
