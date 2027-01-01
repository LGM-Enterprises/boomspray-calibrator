package io.github.lgm_enterprises.boomspray.domain.model

/**
 * Nozzle sizes on the reference chart, with the colour and rated flow at 3 bar (300 kPa)
 * given in ISO 10625:2018. [code] is the number printed on the nozzle.
 */
enum class NozzleSize(val code: String, val colour: String, val ratedLMin: Double) {
    SIZE_01("01", "Orange", 0.4),
    SIZE_015("015", "Green", 0.6),
    SIZE_02("02", "Yellow", 0.8),
    SIZE_025("025", "Violet", 1.0),
    SIZE_03("03", "Blue", 1.2),
    SIZE_035("035", "Purple red", 1.4),
    SIZE_04("04", "Red", 1.6),
    SIZE_05("05", "Brown", 2.0),
    SIZE_06("06", "Grey", 2.4),
    SIZE_08("08", "White", 3.2),
    SIZE_10("10", "Light blue", 4.0),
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
)
