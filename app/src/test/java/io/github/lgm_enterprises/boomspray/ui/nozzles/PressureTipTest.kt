package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.PressureCheck
import io.github.lgm_enterprises.boomspray.domain.model.NozzleModel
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
        fits.forEach { (bar, fit) -> assertEquals("$bar", fit, PressureCheck.fit(type.range, bar)) }
        assertEquals(PressureFit.BELOW_BEST, PressureCheck.fit(type.range, PressureUnit.PSI.toBar(29.0)))
    }

    @Test
    fun rangesAreInOrder() {
        (NozzleType.entries.map { it.range } + NozzleModel.entries.map { it.range }).forEach {
            val ends = listOf(it.lowest, it.bestFrom, it.sureTo, it.highest)
            assertEquals(ends.sorted(), ends)
        }
    }

    @Test
    fun tipSaysWhetherThePressureIsRecommended() {
        assertEquals("3 bar is recommended for this nozzle. GRDC: 3 to 5 bar.", tip(3.0).text)
        assertEquals("1 bar is too low for this nozzle. GRDC: 2 to 6 bar.", tip(1.0).text)
        assertEquals("7 bar is too high for this nozzle. GRDC: 2 to 6 bar.", tip(7.0).text)
        assertTrue(tip(1.0).warning && tip(7.0).warning && tip(5.5).warning)
        assertFalse(tip(3.0).warning || tip(2.5).warning)
        assertEquals("43.5 psi is recommended for this nozzle. GRDC: 43.5 to 72.5 psi.", tip(3.0, PressureUnit.PSI).text)
    }

    @Test
    fun aModelWithItsOwnRangeUsesIt() {
        val dg = NozzleModel.TEEJET_DG
        val spec = NozzleSpec(pressureBar = 5.0, type = dg.type, model = dg)
        assertEquals("5 bar is too high for this nozzle. GRDC: 2 to 4 bar.", pressureTip(spec, PressureUnit.BAR).text)
        assertTrue(NozzleType.entries.all { NozzleModel.ofType(it).isNotEmpty() })
    }

    @Test
    fun tipAsksForWhatIsMissing() {
        assertEquals("Choose the nozzle type to see its recommended pressure.", tip(3.0, of = null).text)
        assertEquals("Recommended for this nozzle: 3 to 5 bar (GRDC).", tip(null).text)
    }
}
