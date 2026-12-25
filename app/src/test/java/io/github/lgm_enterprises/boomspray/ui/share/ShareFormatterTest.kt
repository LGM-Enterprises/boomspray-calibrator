package io.github.lgm_enterprises.boomspray.ui.share

import io.github.lgm_enterprises.boomspray.domain.SprayCalculator
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.Setup
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareFormatterTest {

    /** 2 nozzles x 500 ml, 1 m, 6 km/h = 100 L/ha. A 100 L tank covers 1 ha. */
    @Test
    fun smallHerbicideAmountsAreSharedInMl() {
        val job = Job(
            name = "Small",
            nozzleCount = 2,
            readings = listOf(500.0, 500.0),
            setup = Setup(tankL = 100.0, widthM = 1.0, chemRateLHa = 0.025, areaHa = 1.4, speedKph = 6.0),
        )
        val text = ShareFormatter.format(job.name, SprayCalculator().calculate(job))
        assertTrue(text, "Total herbicide: 35 ml" in text)
        assertTrue(text, "L, herbicide 25 ml" in text)
        assertTrue(text, "L, herbicide 10 ml" in text)
    }
}
