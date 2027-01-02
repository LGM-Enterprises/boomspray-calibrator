package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NozzleSpecFormTest {

    @Test
    fun pressureInPsiOrKpaIsRejected() {
        listOf("300", "40", "0", "abc").forEach {
            val form = NozzleSpecForm(NozzleSize.SIZE_02, it)
            assertTrue(it, form.pressureInvalid)
            assertEquals(null, form.toSpec().pressureBar)
        }
    }

    @Test
    fun blankPressureIsNotAnError() {
        assertFalse(NozzleSpecForm().pressureInvalid)
    }

    @Test
    fun specSurvivesARoundTrip() {
        val spec = NozzleSpec(NozzleSize.SIZE_04, 2.5)
        assertEquals(spec, NozzleSpecForm.from(spec).toSpec())
    }

    @Test
    fun changingTheUnitConvertsThePressure() {
        val bar = NozzleSpecForm(NozzleSize.SIZE_02, "3")
        val kpa = bar.inUnit(PressureUnit.KPA)
        val psi = kpa.inUnit(PressureUnit.PSI)
        assertEquals(listOf("300", "43.5"), listOf(kpa.pressure, psi.pressure))
        assertEquals("3", psi.inUnit(PressureUnit.BAR).pressure)
    }

    /** Otherwise the droplet size check would ask for a recheck after every change of unit. */
    @Test
    fun goingRoundTheUnitsNeverAltersThePressure() {
        val start = NozzleSpecForm(NozzleSize.SIZE_02).copy(unit = PressureUnit.PSI).withPressure("40")
        val round = start.inUnit(PressureUnit.BAR).inUnit(PressureUnit.KPA).inUnit(PressureUnit.PSI)
        assertEquals("40", round.pressure)
        assertEquals(start.toSpec(), round.toSpec())
    }

    @Test
    fun typingAfterAConversionUsesTheNewNumber() {
        val kpa = NozzleSpecForm(NozzleSize.SIZE_02, "3").inUnit(PressureUnit.KPA).withPressure("250")
        assertEquals(2.5, kpa.toSpec().pressureBar!!, 1e-9)
    }

    @Test
    fun kpaTypedAsBarIsKeptWhenTheUnitChanges() {
        val fixed = NozzleSpecForm(NozzleSize.SIZE_02, "300").inUnit(PressureUnit.KPA)
        assertFalse(fixed.pressureInvalid)
        assertEquals(3.0, fixed.toSpec().pressureBar!!, 1e-9)
    }
}
