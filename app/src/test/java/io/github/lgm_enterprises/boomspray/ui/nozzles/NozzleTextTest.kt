package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.NozzleCheck
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NozzleTextTest {

    /** Rated at 789.6 ml/min. */
    private val spec = NozzleSpec(NozzleSize.SIZE_02, pressureBar = 3.0)

    private fun summary(vararg readings: Double?, spec: NozzleSpec = this.spec) =
        NozzleCheck.summarize(readings.toList(), spec)

    @Test
    fun setupTitleLeavesOutWhatIsMissing() {
        assertEquals("24 nozzles, ● 02 at 3 bar", nozzleSetupTitle(24, spec))
        assertEquals("1 nozzle at 2.5 bar", nozzleSetupTitle(1, NozzleSpec(pressureBar = 2.5)))
        assertEquals("24 nozzles, ● 02 at 43.5 psi", nozzleSetupTitle(24, spec, PressureUnit.PSI))
        assertEquals("12 nozzles", nozzleSetupTitle(12, NozzleSpec()))
    }

    @Test
    fun rangeIsShownOnceSizeAndPressureAreKnown() {
        assertEquals("Tolerances (±5%): 750 to 829 ml", nozzleRangeText(summary(null), UnitSystem.METRIC))
        assertEquals("Tolerances (±5%): 25.4 to 28.0 fl oz", nozzleRangeText(summary(null), UnitSystem.US))
        assertEquals(
            "Add the nozzle size and pressure to check readings",
            nozzleRangeText(summary(800.0, spec = NozzleSpec()), UnitSystem.METRIC),
        )
    }

    @Test
    fun ratedFlowIsShownOnceSizeAndPressureAreKnown() {
        assertEquals("Rated flow per nozzle: 790 ml/min", nozzleRatedText(summary(null), UnitSystem.METRIC))
        assertNull(nozzleRatedText(summary(800.0, spec = NozzleSpec()), UnitSystem.METRIC))
    }

    @Test
    fun averageShowsHowFarItIsFromTheRatedFlow() {
        assertEquals("800 ml/min (+1%)", nozzleAverageText(summary(790.0, 810.0, null), UnitSystem.METRIC))
        assertEquals("750 ml/min (-5%)", nozzleAverageText(summary(750.0), UnitSystem.METRIC))
        assertEquals("790 ml/min (0%)", nozzleAverageText(summary(790.0), UnitSystem.METRIC))
        assertEquals("800 ml/min", nozzleAverageText(summary(800.0, spec = NozzleSpec()), UnitSystem.METRIC))
    }

    @Test
    fun oneProblemNozzleIsNamed() {
        assertNull(nozzleProblemTitle(summary(800.0, 810.0, null)))
        // 699 is 88.5%, shown as 89%, so it must be called 11% low and not 12%.
        assertEquals("Nozzle 2 is 11% low", nozzleProblemTitle(summary(800.0, 699.0)))
        assertEquals("Nozzle 1 is 14% high", nozzleProblemTitle(summary(900.0, 800.0)))
    }

    @Test
    fun aReadingStillBeingTypedIsLeftOut() {
        val typingSecond = summary(700.0, 8.0, null)
        assertEquals("Nozzle 1 is 11% low", nozzleProblemTitle(typingSecond.withoutVerdictOn(1)))
        assertNull(nozzleProblemTitle(summary(8.0, null).withoutVerdictOn(0)))
        assertEquals(typingSecond, typingSecond.withoutVerdictOn(null))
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
