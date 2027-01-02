package io.github.lgm_enterprises.boomspray.domain.model

/** Spray fan angle printed on the nozzle. */
enum class FanAngle(val degrees: Int) {
    DEG_80(80),
    DEG_110(110),
    ;

    companion object {
        fun fromDegrees(degrees: Int?): FanAngle? = entries.firstOrNull { it.degrees == degrees }
    }
}

/** What the boom height is worked out from, besides the spray width and nozzle count. */
data class BoomSpec(
    val fanAngle: FanAngle? = null,
    /** Pulse width modulation: nozzles that switch on and off many times a second. */
    val pwm: Boolean = false,
)

/** Boom heights above the target, in metres. */
data class BoomHeightResult(
    val spacingM: Double,
    val spec: BoomSpec,
    /** Calculated height where each fan reaches the point below the next nozzle. */
    val minimumM: Double,
    /** Working height published by GRDC for this setup, or null when it gives none. */
    val publishedM: Double?,
)
