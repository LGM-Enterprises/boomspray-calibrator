package io.github.lgm_enterprises.boomspray.data

import io.github.lgm_enterprises.boomspray.data.db.JobEntity
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletSize
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.FanAngle
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.NozzleLimit
import io.github.lgm_enterprises.boomspray.domain.model.NozzleModel
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import io.github.lgm_enterprises.boomspray.domain.model.Setup
import org.junit.Assert.assertEquals
import org.junit.Test

class JobMapperTest {

    /** Exactly what version code 2 saved, before jobs had a nozzle size and pressure. */
    @Test
    fun jobSavedBeforeTheRatedFlowCheckStillOpens() {
        val data = """{"nozzleCount":3,"readings":[810.0,null,795.0],"setup":{"tankL":3000.0,"widthM":3.0},""" +
            """"additives":[{"name":"EnviroDye","mlPer100L":100.0}]}"""
        val job = JobMapper.toJob(JobEntity(7, "Old job", 1L, data))
        assertEquals(listOf(810.0, null, 795.0), job.readings)
        assertEquals(Setup(tankL = 3000.0, widthM = 3.0), job.setup)
        assertEquals(100.0, job.additives.single().mlPer100L)
        assertEquals(NozzleSpec(null, null, NozzleLimit.FIVE), job.nozzleSpec)
        assertEquals(BoomSpec(), job.boom)
        assertEquals(DropletSpec(), job.droplets)
    }

    @Test
    fun nozzleSpecIsSavedAndLoaded() {
        val spec = NozzleSpec(NozzleSize.SIZE_025, 2.5, NozzleLimit.TEN, NozzleType.TURBO_INDUCTION, NozzleModel.TEEJET_TTI)
        val job = Job(id = 4, name = "New", nozzleCount = 1, readings = listOf(900.0), nozzleSpec = spec)
        assertEquals(job, JobMapper.toJob(JobMapper.toEntity(job, now = 1L)))
    }

    @Test
    fun boomAndDropletChoicesAreSavedAndLoaded() {
        val spec = NozzleSpec(NozzleSize.SIZE_03, 3.0, type = NozzleType.TWIN_JET, model = NozzleModel.LECHLER_IDKT)
        val droplets = DropletSpec(enabled = true, labelMinimum = DropletSize.VERY_COARSE)
            .withNozzle(DropletSize.COARSE, spec)
        val job = Job(name = "Boom", nozzleSpec = spec, boom = BoomSpec(FanAngle.DEG_80, pwm = true), droplets = droplets)
        assertEquals(job, JobMapper.toJob(JobMapper.toEntity(job, now = 1L)))
    }
}
