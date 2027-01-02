package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.FanAngle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BoomHeightTest {

    private val wide = BoomSpec(FanAngle.DEG_110)
    private val widePwm = BoomSpec(FanAngle.DEG_110, pwm = true)

    /** GRDC section 14.2 gives 0.35 m at 50 cm spacing and about 18 cm at 25 cm spacing for 110 degree nozzles. */
    @Test
    fun minimumMatchesGrdc() {
        assertEquals(0.350, BoomHeight.minimumM(0.5, FanAngle.DEG_110), 0.001)
        assertEquals(0.175, BoomHeight.minimumM(0.25, FanAngle.DEG_110), 0.001)
        assertEquals(0.596, BoomHeight.minimumM(0.5, FanAngle.DEG_80), 0.001)
    }

    @Test
    fun spacingComesFromWidthAndNozzleCount() {
        assertEquals(0.5, BoomHeight.calculate(18.0, 36, wide)!!.spacingM, 1e-9)
    }

    @Test
    fun publishedHeightsAreOnlyForTheSetupsGrdcGives() {
        assertEquals(0.5, BoomHeight.calculate(18.0, 36, wide)!!.publishedM)
        assertEquals(0.7, BoomHeight.calculate(18.0, 36, widePwm)!!.publishedM)
        assertEquals(0.5, BoomHeight.calculate(9.0, 36, widePwm)!!.publishedM)
        assertNull(BoomHeight.calculate(9.0, 36, wide)!!.publishedM)
        assertNull(BoomHeight.calculate(0.381 * 36, 36, widePwm)!!.publishedM)
        assertNull(BoomHeight.calculate(18.0, 36, BoomSpec(FanAngle.DEG_80, pwm = true))!!.publishedM)
    }

    @Test
    fun aSlightlyRoundedWidthStillCountsAs50Cm() {
        assertEquals(0.5, BoomHeight.calculate(18.2, 36, wide)!!.publishedM)
    }

    @Test
    fun noHeightUntilWidthAndFanAngleAreKnown() {
        assertNull(BoomHeight.calculate(null, 36, wide))
        assertNull(BoomHeight.calculate(0.0, 36, wide))
        assertNull(BoomHeight.calculate(18.0, 36, BoomSpec()))
    }
}
