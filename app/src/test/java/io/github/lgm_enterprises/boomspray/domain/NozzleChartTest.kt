package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NozzleChartTest {

    @Test
    fun size02MatchesKnownFlows() {
        assertEquals(0.653, NozzleChart.flowLMin(NozzleSize.SIZE_02, 2.0), 0.0005)
        assertEquals(0.800, NozzleChart.flowLMin(NozzleSize.SIZE_02, 3.0), 0.0005)
        assertEquals(0.924, NozzleChart.flowLMin(NozzleSize.SIZE_02, 4.0), 0.0005)
    }

    @Test
    fun ratedFlowsAtThreeBarMatchIso10625() {
        val expected = mapOf(
            "01" to 0.4, "015" to 0.6, "02" to 0.8, "025" to 1.0, "03" to 1.2, "035" to 1.4,
            "04" to 1.6, "05" to 2.0, "06" to 2.4, "08" to 3.2, "10" to 4.0,
        )
        assertEquals(expected, NozzleSize.entries.associate { it.code to NozzleChart.flowLMin(it, 3.0) })
    }

    @Test
    fun noRatedFlowWithoutAUsablePressure() {
        listOf(null, 0.0, -1.0, 40.0, 300.0).forEach {
            assertNull("$it bar", NozzleChart.ratedMlMin(NozzleSpec(NozzleSize.SIZE_02, it)))
        }
        assertNull(NozzleChart.ratedMlMin(NozzleSpec(size = null, pressureBar = 3.0)))
    }
}
