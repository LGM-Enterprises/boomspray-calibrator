package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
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
}
