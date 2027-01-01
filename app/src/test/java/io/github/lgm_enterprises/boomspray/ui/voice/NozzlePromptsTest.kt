package io.github.lgm_enterprises.boomspray.ui.voice

import org.junit.Assert.assertEquals
import org.junit.Test

class NozzlePromptsTest {

    @Test
    fun promptsNameTheNozzle() {
        assertEquals("Measuring nozzle 1 of 12.", NozzlePrompts.measuring(1, 12))
        assertEquals("Time's up. Enter nozzle 7.", NozzlePrompts.timeUp(7))
    }

    @Test
    fun countdownSpeaksOnceAtTenSeconds() {
        assertEquals(listOf("10 seconds left."), (59 downTo 0).mapNotNull(NozzlePrompts::countdown))
    }
}
