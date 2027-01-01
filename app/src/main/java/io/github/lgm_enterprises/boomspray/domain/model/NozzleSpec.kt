package io.github.lgm_enterprises.boomspray.domain.model

/**
 * Nozzle sizes on the reference chart. [code] is the number printed on the nozzle: its flow in tenths of a
 * US gallon a minute at 40 psi, which GRDC's guide also uses. Colours are from ISO 10625:2018.
 */
enum class NozzleSize(val code: String, val colour: String, val usGallonsPerMin: Double) {
    SIZE_01("01", "Orange", 0.1),
    SIZE_015("015", "Green", 0.15),
    SIZE_02("02", "Yellow", 0.2),
    SIZE_025("025", "Violet", 0.25),
    SIZE_03("03", "Blue", 0.3),
    SIZE_035("035", "Purple red", 0.35),
    SIZE_04("04", "Red", 0.4),
    SIZE_05("05", "Brown", 0.5),
    SIZE_06("06", "Grey", 0.6),
    SIZE_08("08", "White", 0.8),
    SIZE_10("10", "Light blue", 1.0),
    ;

    /** GRDC's Standard Nozzle Selection Guide covers only the commonest sizes. */
    val inGrdcGuide: Boolean get() = this !in listOf(SIZE_035, SIZE_06, SIZE_08, SIZE_10)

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
)
