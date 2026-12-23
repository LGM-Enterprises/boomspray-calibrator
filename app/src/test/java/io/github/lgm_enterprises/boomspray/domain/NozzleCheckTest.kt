package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NozzleCheckTest {

    @Test
    fun statusLimitsMatchSpreadsheet() {
        assertEquals(NozzleStatus.BLANK, NozzleCheck.status(null))
        assertEquals(NozzleStatus.LOW, NozzleCheck.status(0.8999))
        assertEquals(NozzleStatus.OK, NozzleCheck.status(0.9))
        assertEquals(NozzleStatus.OK, NozzleCheck.status(1.1))
        assertEquals(NozzleStatus.HIGH, NozzleCheck.status(1.1001))
    }

    @Test
    fun blankReadingsAreIgnored() {
        val s = NozzleCheck.summarize(listOf(null, 400.0, 600.0))
        assertEquals(2, s.tested)
        assertEquals(500.0, s.averageMlMin!!, 0.0)
        assertEquals(NozzleStatus.BLANK, s.nozzles[0].status)
        assertEquals(NozzleStatus.LOW, s.nozzles[1].status)
        assertEquals(NozzleStatus.HIGH, s.nozzles[2].status)
    }

    @Test
    fun allZeroReadingsGiveNoAverage() {
        val s = NozzleCheck.summarize(listOf(0.0, 0.0))
        assertEquals(2, s.tested)
        assertNull(s.totalMlMin)
        assertNull(s.averageMlMin)
    }

    @Test
    fun nozzleCountLimitsActiveReadings() {
        val job = Job(name = "t", nozzleCount = 2, readings = listOf(1.0, 2.0, 3.0))
        assertEquals(listOf(1.0, 2.0), job.activeReadings())
        assertEquals(listOf(1.0, null, null), job.copy(nozzleCount = 3, readings = listOf(1.0)).activeReadings())
    }
}
