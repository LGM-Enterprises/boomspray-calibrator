package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.AreaUnit
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.Setup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaddockAreaTest {

    private val job = Job(name = "Test", setup = Setup(areaHa = 50.0))

    private fun JobForm.shown() = setupText(SetupField.AREA)
    private fun JobForm.hectares() = toJob().setup.areaHa

    @Test
    fun switchingToAcresAndBackKeepsTheSamePaddock() {
        val acres = JobForm.from(job).inAreaUnit(AreaUnit.ACRES)
        assertEquals("123.553", acres.shown())
        assertEquals(50.0, acres.hectares()!!, 0.0)
        assertEquals("50", acres.inAreaUnit(AreaUnit.HECTARES).shown())
    }

    @Test
    fun typedAcresAreStoredAsHectares() {
        val form = JobForm.from(job, areaUnit = AreaUnit.ACRES).withSetup(SetupField.AREA, "100")
        assertEquals(40.468564224, form.hectares()!!, 1e-9)
        assertNull(form.withSetup(SetupField.AREA, "").hectares())
    }

    @Test
    fun otherBoxesDoNotDisturbTheExactSize() {
        val form = JobForm.from(job, areaUnit = AreaUnit.ACRES).withSetup(SetupField.TANK, "3000")
        assertEquals(50.0, form.hectares()!!, 0.0)
    }
}
