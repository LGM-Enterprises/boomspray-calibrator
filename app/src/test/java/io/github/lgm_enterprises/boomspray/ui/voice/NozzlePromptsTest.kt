package io.github.lgm_enterprises.boomspray.ui.voice

import org.junit.Assert.assertEquals
import org.junit.Test

class NozzlePromptsTest {

    @Test
    fun promptsNameTheNozzle() {
        assertEquals("Measuring nozzle 1 of 12.", NozzlePrompts.measuring(1, 12))
        assertEquals("790. Say next for nozzle 7.", NozzlePrompts.saved(790.0, next = 6))
        assertEquals("790. All nozzles entered.", NozzlePrompts.saved(790.0, next = null))
    }
}
