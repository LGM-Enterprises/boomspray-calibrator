package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.DropletSize
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleModel
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DropletCheckTest {

    private val nozzles = NozzleSpec(NozzleSize.SIZE_03, pressureBar = 3.0)
    private val label = DropletSpec(enabled = true, labelMinimum = DropletSize.VERY_COARSE)

    private fun status(size: DropletSize) = DropletCheck.check(label.withNozzle(size, nozzles), nozzles)?.status

    @Test
    fun sameCategoryOrCoarserMeetsTheLabel() {
        assertEquals(DropletStatus.TOO_FINE, status(DropletSize.COARSE))
        assertEquals(DropletStatus.MEETS_LABEL, status(DropletSize.VERY_COARSE))
        assertEquals(DropletStatus.MEETS_LABEL, status(DropletSize.ULTRA_COARSE))
    }

    @Test
    fun noResultWhenTurnedOff() {
        assertNull(DropletCheck.check(label.withNozzle(DropletSize.FINE, nozzles).copy(enabled = false), nozzles))
    }

    @Test
    fun incompleteUntilBothAreChosen() {
        assertEquals(DropletStatus.INCOMPLETE, DropletCheck.check(label, nozzles)?.status)
        val noLabel = DropletSpec(enabled = true).withNozzle(DropletSize.COARSE, nozzles)
        assertEquals(DropletStatus.INCOMPLETE, DropletCheck.check(noLabel, nozzles)?.status)
    }

    @Test
    fun changingPressureOrNozzleSizeAsksForARecheck() {
        val chosen = label.withNozzle(DropletSize.VERY_COARSE, nozzles)
        assertEquals(DropletStatus.RECHECK, DropletCheck.check(chosen, nozzles.copy(pressureBar = 4.0))?.status)
        val typed = nozzles.copy(type = NozzleType.PRE_ORIFICE)
        assertNotEquals(DropletStatus.RECHECK, DropletCheck.check(chosen, typed)?.status)
        val withType = chosen.withNozzle(chosen.nozzle!!, typed)
        assertEquals(DropletStatus.RECHECK, DropletCheck.check(withType, typed.copy(type = NozzleType.FLAT_FAN))?.status)
        assertEquals(DropletStatus.RECHECK, DropletCheck.check(chosen, nozzles.copy(size = NozzleSize.SIZE_02))?.status)
    }

    @Test
    fun changingATypePickedAfterTheDropletSizeAsksForARecheck() {
        val typed = nozzles.copy(type = NozzleType.PRE_ORIFICE)
        val chosen = label.withNozzle(DropletSize.VERY_COARSE, nozzles).noting(typed.type, null)
        assertEquals(DropletStatus.MEETS_LABEL, DropletCheck.check(chosen, typed)?.status)
        val other = typed.copy(type = NozzleType.FLAT_FAN)
        assertEquals(DropletStatus.RECHECK, DropletCheck.check(chosen.noting(other.type, null), other)?.status)
    }

    @Test
    fun changingTheModelAsksForARecheckButNamingItDoesNot() {
        val typed = nozzles.copy(type = NozzleType.FLAT_FAN)
        val xr = typed.copy(model = NozzleModel.TEEJET_XR)
        val chosen = label.withNozzle(DropletSize.VERY_COARSE, typed).noting(xr.type, xr.model)
        assertEquals(DropletStatus.MEETS_LABEL, DropletCheck.check(chosen, xr)?.status)
        val other = typed.copy(model = NozzleModel.HARDI_F)
        assertEquals(DropletStatus.RECHECK, DropletCheck.check(chosen.noting(other.type, other.model), other)?.status)
    }
}
