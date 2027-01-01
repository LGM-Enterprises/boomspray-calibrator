package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.NozzleCheck
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OutsideNozzlesTextTest {

    private val spec = NozzleSpec(NozzleSize.SIZE_02, pressureBar = 3.0)

    private fun text(vararg readings: Double?) = outsideNozzlesText(NozzleCheck.summarize(readings.toList(), spec))

    @Test
    fun countsLowAndHighNozzles() {
        assertNull(text(800.0, 810.0, null))
        assertEquals("1 nozzle is outside the ±5% limit.", text(800.0, 700.0))
        assertEquals("2 nozzles are outside the ±5% limit.", text(900.0, 700.0, 800.0))
    }
}
