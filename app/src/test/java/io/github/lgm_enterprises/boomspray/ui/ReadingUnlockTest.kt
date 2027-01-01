package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingUnlockTest {
    private fun form(vararg readings: String) = JobForm(
        id = 1,
        name = "Test",
        nozzleCount = readings.size,
        readings = readings.toList(),
        setup = emptyMap(),
        additives = emptyList(),
    )

    private fun JobForm.unlocked() = (0 until nozzleCount).map { isReadingUnlocked(it) }

    @Test
    fun emptyJobOnlyUnlocksTheFirstNozzle() {
        assertEquals(listOf(true, false, false), form("", "", "").unlocked())
    }

    @Test
    fun fillingANozzleUnlocksTheNextOne() {
        assertEquals(listOf(true, true, true, false), form("800", "790", "", "").unlocked())
    }

    @Test
    fun clearingANozzleKeepsLaterFilledNozzlesUnlocked() {
        // Nozzle 2 cleared: nozzle 3 has text so stays open, nozzle 4 follows a filled box.
        assertEquals(listOf(true, true, true, true), form("800", "", "790", "").unlocked())
    }

    @Test
    fun clearingANozzleLocksTheEmptyOneAfterIt() {
        assertEquals(listOf(true, true, false), form("800", "", "").unlocked())
    }

    /** A job opens on its nozzle details until they are complete and testing has begun. */
    @Test
    fun testsHaveStartedOnlyWithCompleteDetailsAndAReading() {
        val spec = NozzleSpecForm(NozzleSize.SIZE_02, "3")
        assertTrue(form("800", "").copy(nozzleSpec = spec).nozzleTestsStarted)
        assertFalse(form("", "").copy(nozzleSpec = spec).nozzleTestsStarted)
        assertFalse(form("800", "").copy(nozzleSpec = spec.withPressure("")).nozzleTestsStarted)
    }
}
