package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.NozzleCheck
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NozzleTextTest {

    /** Rated at 800 ml/min. */
    private val spec = NozzleSpec(NozzleSize.SIZE_02, pressureBar = 3.0)

    private fun summary(vararg readings: Double?, spec: NozzleSpec = this.spec) =
        NozzleCheck.summarize(readings.toList(), spec)

    @Test
    fun setupTitleLeavesOutWhatIsMissing() {
        assertEquals("24 nozzles, size 02, 3 bar", nozzleSetupTitle(24, spec))
        assertEquals("1 nozzle, 2.5 bar", nozzleSetupTitle(1, NozzleSpec(pressureBar = 2.5)))
        assertEquals("12 nozzles", nozzleSetupTitle(12, NozzleSpec()))
    }

    @Test
    fun rangeIsShownOnceSizeAndPressureAreKnown() {
        assertEquals("Within ±5%: 760 to 840 ml", nozzleRangeText(summary(null)))
        assertEquals(
            "Add the nozzle size and pressure to check readings",
            nozzleRangeText(summary(800.0, spec = NozzleSpec())),
        )
    }

    @Test
    fun oneProblemNozzleIsNamed() {
        assertNull(nozzleProblemTitle(summary(800.0, 810.0, null)))
        // 700 is 87.5%, shown as 88%, so it must be called 12% low and not 13%.
        assertEquals("Nozzle 2 is 12% low", nozzleProblemTitle(summary(800.0, 700.0)))
        assertEquals("Nozzle 1 is 13% high", nozzleProblemTitle(summary(900.0, 800.0)))
    }

    @Test
    fun severalProblemNozzlesAreCounted() {
        assertEquals("2 nozzles are outside the ±5% limit", nozzleProblemTitle(summary(900.0, 700.0, 800.0)))
    }

    @Test
    fun tallySaysHowReadingsCompare() {
        assertNull(nozzleTally(summary(null, null)))
        assertNull(nozzleTally(summary(700.0, spec = NozzleSpec())))
        assertEquals("All within limit", nozzleTally(summary(800.0, null)))
        assertEquals("1 low", nozzleTally(summary(800.0, 700.0)))
        assertEquals("1 low, 2 high", nozzleTally(summary(900.0, 700.0, 950.0)))
    }
}
