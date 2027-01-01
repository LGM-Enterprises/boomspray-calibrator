package io.github.lgm_enterprises.boomspray.ui.nozzles

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CountWindowTest {

    @Test
    fun theChosenNumberStartsInTheMiddle() {
        assertEquals(10..12, CountWindow.around(11).numbers)
        assertEquals(13..15, CountWindow.around(11).up().numbers)
        assertEquals(7..9, CountWindow.around(11).down().numbers)
    }

    @Test
    fun onlyUsableCountsAreShown() {
        assertEquals(1..3, CountWindow.around(1).numbers)
        assertEquals(1..3, CountWindow.around(3).down().numbers)
        assertEquals(98..100, CountWindow.around(100).numbers)
        assertEquals(98..100, CountWindow.around(97).up().numbers)
        assertFalse(CountWindow.around(1).canGoDown)
        assertFalse(CountWindow.around(100).canGoUp)
    }
}
