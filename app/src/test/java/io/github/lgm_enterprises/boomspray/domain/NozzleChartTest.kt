package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NozzleChartTest {

    /** L/min from GRDC's Standard Nozzle Selection Guide (Oct 2024), at 1.5, 2, 3, 4, 5, 6, 7 and 8 bar. */
    private val guide = mapOf(
        "01" to listOf(0.28, 0.32, 0.40, 0.46, 0.51, 0.56, 0.60, 0.65),
        "015" to listOf(0.42, 0.48, 0.59, 0.68, 0.76, 0.84, 0.91, 0.96),
        "02" to listOf(0.56, 0.65, 0.79, 0.91, 1.02, 1.12, 1.21, 1.29),
        "025" to listOf(0.70, 0.81, 0.99, 1.14, 1.27, 1.40, 1.51, 1.61),
        "03" to listOf(0.84, 0.97, 1.18, 1.37, 1.53, 1.68, 1.81, 1.93),
        "04" to listOf(1.12, 1.29, 1.58, 1.82, 2.04, 2.23, 2.41, 2.58),
        "05" to listOf(1.40, 1.61, 1.97, 2.28, 2.55, 2.79, 3.02, 3.22),
    )

    /** Within 0.01, because the guide rounds a few of its own figures down. */
    @Test
    fun flowsMatchGrdcGuide() {
        assertEquals(guide.keys, NozzleSize.entries.filter { it.inGrdcGuide }.map { it.code }.toSet())
        guide.forEach { (code, flows) ->
            val size = NozzleSize.fromCode(code)!!
            NozzleChart.PRESSURES_BAR.zip(flows).forEach { (bar, flow) ->
                assertEquals("$code at $bar bar", flow, NozzleChart.flowLMin(size, bar), 0.0101)
            }
        }
    }

    @Test
    fun aPressureTheGuideLacksGetsItsOwnColumn() {
        assertEquals(NozzleChart.PRESSURES_BAR, NozzleChart.columnsFor(null))
        assertEquals(NozzleChart.PRESSURES_BAR, NozzleChart.columnsFor(3.0))
        assertEquals(NozzleChart.PRESSURES_BAR, NozzleChart.columnsFor(PressureUnit.PSI.toBar(29.0)))
        assertEquals(listOf(1.5, 2.0, 2.5, 3.0), NozzleChart.columnsFor(2.5).take(4))
        assertEquals(10.0, NozzleChart.columnsFor(10.0).last(), 0.0)
    }

    @Test
    fun noRatedFlowWithoutAUsablePressure() {
        listOf(null, 0.0, -1.0, 40.0, 300.0).forEach {
            assertNull("$it bar", NozzleChart.ratedMlMin(NozzleSpec(NozzleSize.SIZE_02, it)))
        }
        assertNull(NozzleChart.ratedMlMin(NozzleSpec(size = null, pressureBar = 3.0)))
    }
}
