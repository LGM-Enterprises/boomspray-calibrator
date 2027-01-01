package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.NozzleLimit
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NozzleCheckTest {

    /** Size 02 at 3 bar: rated at 789.6 ml/min. */
    private val spec = NozzleSpec(NozzleSize.SIZE_02, pressureBar = 3.0)

    private fun statuses(spec: NozzleSpec, vararg readings: Double?) =
        NozzleCheck.summarize(readings.toList(), spec).nozzles.map { it.status }

    @Test
    fun limitsAreFivePercentEitherSideOfRatedFlow() {
        val s = NozzleCheck.summarize(listOf(751.0, 829.0, 750.0, 830.0), spec)
        assertEquals(789.6, s.ratedMlMin!!, 0.05)
        assertEquals(750.1, s.lowerLimit!!, 0.05)
        assertEquals(829.1, s.upperLimit!!, 0.05)
        val expected = listOf(NozzleStatus.OK, NozzleStatus.OK, NozzleStatus.LOW, NozzleStatus.HIGH)
        assertEquals(expected, s.nozzles.map { it.status })
    }

    @Test
    fun averageLeavesOutNozzlesNotTestedYet() {
        assertEquals(800.0, NozzleCheck.summarize(listOf(790.0, null, 810.0), spec).averageMlMin!!, 1e-9)
        assertNull(NozzleCheck.summarize(listOf(null), spec).averageMlMin)
    }

    @Test
    fun tenPercentLimitWidensBothSides() {
        val ten = spec.copy(limit = NozzleLimit.TEN)
        val expected = listOf(NozzleStatus.LOW, NozzleStatus.OK, NozzleStatus.OK, NozzleStatus.HIGH)
        assertEquals(expected, statuses(ten, 710.0, 711.0, 868.0, 869.0))
    }

    /** The old check against the average passed this boom. */
    @Test
    fun evenlyWornBoomIsFlagged() {
        assertEquals(List(3) { NozzleStatus.HIGH }, statuses(spec, 920.0, 920.0, 920.0))
    }

    @Test
    fun oneBadNozzleDoesNotChangeTheOthers() {
        assertEquals(listOf(NozzleStatus.OK, NozzleStatus.LOW), statuses(spec, 800.0, 100.0))
    }

    @Test
    fun noVerdictUntilSizeAndPressureAreKnown() {
        listOf(NozzleSpec(), spec.copy(size = null), spec.copy(pressureBar = null)).forEach {
            val s = NozzleCheck.summarize(listOf(800.0, 100.0), it)
            assertNull(s.ratedMlMin)
            assertEquals(900.0, s.totalMlMin!!, 0.0)
            assertEquals(List(2) { NozzleStatus.BLANK }, s.nozzles.map { n -> n.status })
        }
    }

    @Test
    fun blankReadingsAreIgnoredButZeroIsABlockedNozzle() {
        val s = NozzleCheck.summarize(listOf(null, 0.0), spec)
        assertEquals(1, s.tested)
        assertNull(s.totalMlMin)
        assertEquals(listOf(NozzleStatus.BLANK, NozzleStatus.LOW), s.nozzles.map { it.status })
    }

    @Test
    fun nozzleCountLimitsActiveReadings() {
        val job = Job(name = "t", nozzleCount = 2, readings = listOf(1.0, 2.0, 3.0))
        assertEquals(listOf(1.0, 2.0), job.activeReadings())
        assertEquals(listOf(1.0, null, null), job.copy(nozzleCount = 3, readings = listOf(1.0)).activeReadings())
    }
}
