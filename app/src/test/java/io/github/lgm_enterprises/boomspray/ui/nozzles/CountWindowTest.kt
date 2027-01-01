package io.github.lgm_enterprises.boomspray.ui.nozzles

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CountWindowTest {

    @Test
    fun thirdNumberIsAMultipleOfThree() {
        assertEquals(19..21, CountWindow.holding(19).numbers)
        assertEquals(19..21, CountWindow.holding(21).numbers)
        assertEquals(22..24, CountWindow.holding(21).up().numbers)
        assertEquals(16..18, CountWindow.holding(21).down().numbers)
    }

    @Test
    fun staysWithinTheCountsAllowed() {
        assertEquals(1..3, CountWindow.holding(1).down().numbers)
        assertEquals(98..100, CountWindow.holding(100).up().numbers)
        assertEquals(97..99, CountWindow.holding(100).down().numbers)
        assertFalse(CountWindow.holding(1).canGoDown)
        assertFalse(CountWindow.holding(100).canGoUp)
        (1..100).forEach { assertTrue("$it", it in CountWindow.holding(it).numbers) }
    }
}
