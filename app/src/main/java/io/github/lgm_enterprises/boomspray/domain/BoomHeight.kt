package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.BoomHeightResult
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.FanAngle
import kotlin.math.abs
import kotlin.math.tan

/** Boom height above the target that gives a double overlap: each fan reaches the point below the next nozzle. */
object BoomHeight {
    private const val SPACING_TOLERANCE_M = 0.01

    private data class Published(val spacingM: Double, val pwm: Boolean, val heightM: Double)

    /** GRDC Spray Application Manual, sections 14.2 and 17.3. All are for 110 degree nozzles. */
    private val PUBLISHED = listOf(
        Published(spacingM = 0.50, pwm = false, heightM = 0.50),
        Published(spacingM = 0.50, pwm = true, heightM = 0.70),
        Published(spacingM = 0.25, pwm = true, heightM = 0.50),
    )

    /** Null until the spray width and fan angle are known. */
    fun calculate(widthM: Double?, nozzleCount: Int, spec: BoomSpec): BoomHeightResult? {
        val angle = spec.fanAngle ?: return null
        val width = widthM?.takeIf { it > 0 } ?: return null
        if (nozzleCount < 1) return null
        val spacing = width / nozzleCount
        return BoomHeightResult(spacing, spec, minimumM(spacing, angle), publishedM(spacing, spec))
    }

    fun minimumM(spacingM: Double, angle: FanAngle): Double = spacingM / tan(Math.toRadians(angle.degrees / 2.0))

    private fun publishedM(spacingM: Double, spec: BoomSpec): Double? {
        if (spec.fanAngle != FanAngle.DEG_110) return null
        return PUBLISHED.firstOrNull { it.pwm == spec.pwm && abs(it.spacingM - spacingM) <= SPACING_TOLERANCE_M }?.heightM
    }
}
