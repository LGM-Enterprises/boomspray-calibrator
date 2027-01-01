package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.ui.nozzles.usableNozzleCount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NumberInputTest {

    @Test
    fun ordinaryNumbersAreKeptAsTyped() {
        listOf("", "802", "1.5", "1,5", ".5", "12.").forEach { assertEquals(it, cleanNumber(it, allowDecimal = true)) }
    }

    @Test
    fun keysThatCannotBePartOfANumberAreDropped() {
        assertEquals("85", cleanNumber("-8 5", allowDecimal = true))
        assertEquals("1.55", cleanNumber("1.5.5", allowDecimal = true))
        assertEquals("15", cleanNumber("1e5", allowDecimal = true))
    }

    @Test
    fun wholeNumberBoxesDropTheDecimalPoint() = assertEquals("24", cleanNumber("2.4", allowDecimal = false))

    @Test
    fun longNumbersAreCutShort() = assertEquals("123456789", cleanNumber("12345678901", allowDecimal = true))

    @Test
    fun nozzleCountMustBeInRange() {
        assertEquals(1, usableNozzleCount("1"))
        assertEquals(100, usableNozzleCount("100"))
        listOf("", "0", "101", "1000").forEach { assertNull(it, usableNozzleCount(it)) }
    }
}
