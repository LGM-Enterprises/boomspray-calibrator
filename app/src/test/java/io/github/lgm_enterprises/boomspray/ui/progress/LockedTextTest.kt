package io.github.lgm_enterprises.boomspray.ui.progress

import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LockedTextTest {

    private val full = SetupField.entries.associateWith { "5" }

    private fun form(vararg readings: String, setup: Map<SetupField, String> = full) =
        JobForm(1, "Test", readings.size, readings.toList(), setup, additives = emptyList())

    @Test
    fun saysHowManyNozzlesAreLeft() {
        assertEquals("Enter all 3 nozzles to open Setup.", lockedText(Step.SETUP, form("", "", "")))
        assertEquals("Enter the other 2 nozzles to open Results.", lockedText(Step.RESULTS, form("800", "", "")))
        assertEquals("Enter nozzle 2 to open Setup.", lockedText(Step.SETUP, form("800", "")))
    }

    @Test
    fun saysHowManySetupBoxesAreLeft() {
        val oneLeft = form("800", setup = full + (SetupField.TANK to ""))
        val twoLeft = form("800", setup = full + (SetupField.TANK to "") + (SetupField.AREA to "0"))
        assertEquals("Fill in 1 more box in Setup to open Results.", lockedText(Step.RESULTS, oneLeft))
        assertEquals("Fill in 2 more boxes in Setup to open Results.", lockedText(Step.RESULTS, twoLeft))
    }

    @Test
    fun openStepsHaveNoText() {
        assertEquals(listOf(null, null, null), Step.entries.map { lockedText(it, form("800")) })
        assertNull(lockedText(Step.NOZZLES, form("")))
    }

    @Test
    fun lockedStepsAreStillListed() {
        val marks = StepProgress.allSteps(form("800", ""), null).map { it.mark }
        assertEquals(listOf(StepMark.NONE, StepMark.LOCKED, StepMark.LOCKED), marks)
    }
}
