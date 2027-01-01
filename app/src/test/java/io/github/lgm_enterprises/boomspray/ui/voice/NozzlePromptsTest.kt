package io.github.lgm_enterprises.boomspray.ui.voice

import io.github.lgm_enterprises.boomspray.domain.NozzleCheck
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NozzlePromptsTest {

    private fun spoken(reading: Double?, spec: NozzleSpec, last: Boolean = false) =
        NozzlePrompts.reading(NozzleCheck.summarize(listOf(reading), spec).nozzles.single(), last)

    private val spec = NozzleSpec(NozzleSize.SIZE_02, pressureBar = 3.0)

    @Test
    fun promptsNameTheNozzle() {
        assertEquals("Measuring nozzle 1 of 12.", NozzlePrompts.measuring(1, 12))
        assertEquals("Time's up. Enter nozzle 7.", NozzlePrompts.timeUp(7))
    }

    @Test
    fun countdownSpeaksOnceAtTenSeconds() {
        assertEquals(listOf("10 seconds left."), (59 downTo 0).mapNotNull(NozzlePrompts::countdown))
    }

    @Test
    fun readingIsReadBackWithItsVerdict() {
        assertEquals("810, within limit.", spoken(810.0, spec))
        assertEquals("700, 12 percent low.", spoken(700.0, spec))
        assertEquals("1050.", spoken(1050.0, NozzleSpec()))
        assertEquals("810, within limit. All nozzles entered.", spoken(810.0, spec, last = true))
        assertNull(spoken(null, spec))
    }
}
