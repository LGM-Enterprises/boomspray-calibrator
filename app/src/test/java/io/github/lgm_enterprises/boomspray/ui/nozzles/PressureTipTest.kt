package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.PressureCheck
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import io.github.lgm_enterprises.boomspray.domain.model.PressureFit
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PressureTipTest {

    private val type = NozzleType.LOW_PRESSURE_AI

    private fun tip(bar: Double?, unit: PressureUnit = PressureUnit.BAR, of: NozzleType? = type) =
        pressureTip(NozzleSpec(pressureBar = bar, type = of), unit)

    @Test
    fun fitFollowsTheTypesRange() {
        val fits = mapOf(
            1.9 to PressureFit.TOO_LOW, 2.0 to PressureFit.BELOW_BEST, 3.0 to PressureFit.RECOMMENDED,
            5.0 to PressureFit.RECOMMENDED, 5.5 to PressureFit.HIGH_FOR_SOME, 6.5 to PressureFit.TOO_HIGH,
        )
        fits.forEach { (bar, fit) -> assertEquals("$bar", fit, PressureCheck.fit(type, bar)) }
        assertEquals(PressureFit.BELOW_BEST, PressureCheck.fit(type, PressureUnit.PSI.toBar(29.0)))
    }

    @Test
    fun rangesAreInOrder() {
        NozzleType.entries.forEach {
            val ends = listOf(it.lowestBar, it.bestFromBar, it.sureToBar, it.highestBar)
            assertEquals(it.name, ends.sorted(), ends)
        }
    }

    @Test
    fun tipSaysWhetherThePressureIsRecommended() {
        assertEquals("3 bar is recommended for this type. GRDC: 3 to 5 bar.", tip(3.0).text)
        assertEquals("1 bar is too low for this type. GRDC's range is 2 to 6 bar.", tip(1.0).text)
        assertTrue(tip(1.0).warning && tip(7.0).warning && tip(5.5).warning)
        assertFalse(tip(3.0).warning || tip(2.5).warning)
        assertEquals("43.5 psi is recommended for this type. GRDC: 43.5 to 72.5 psi.", tip(3.0, PressureUnit.PSI).text)
    }

    @Test
    fun tipAsksForWhatIsMissing() {
        assertEquals("Choose the nozzle type to see its recommended pressure.", tip(3.0, of = null).text)
        assertEquals("Recommended for this type: 3 to 5 bar (GRDC).", tip(null).text)
    }
}
