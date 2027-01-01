package io.github.lgm_enterprises.boomspray.ui.setup

import io.github.lgm_enterprises.boomspray.domain.BoomHeight
import io.github.lgm_enterprises.boomspray.domain.DropletCheck
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletSize
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.FanAngle
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.AdditiveForm
import io.github.lgm_enterprises.boomspray.ui.common.FoldSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class SetupSummariesTest {

    private fun summary(additives: List<AdditiveForm>) = SetupSummaries.additives(additives, UnitSystem.METRIC).text

    @Test
    fun onlyAdditivesWithADoseAreListed() {
        assertEquals("None", summary(listOf(AdditiveForm("EnviroDye", ""))))
        val additives = listOf(AdditiveForm("EnviroDye", "100"), AdditiveForm("Wetter", ""), AdditiveForm("", "50"))
        assertEquals("EnviroDye 100 ml, Additive 3 50 ml per 100 L", summary(additives))
    }

    private fun boom(spec: BoomSpec, widthM: Double?) =
        SetupSummaries.boomHeight(spec, BoomHeight.calculate(widthM, nozzleCount = 24, spec), UnitSystem.METRIC).text

    @Test
    fun boomHeightSaysWhichKindOfHeightItIs() {
        assertEquals("Choose the fan angle to see it", boom(BoomSpec(), 12.0))
        assertEquals("110° fan", boom(BoomSpec(FanAngle.DEG_110), null))
        assertEquals("110° fan, usual height 50 cm", boom(BoomSpec(FanAngle.DEG_110), 12.0))
        assertEquals("110° fan, PWM, at least 70 cm", boom(BoomSpec(FanAngle.DEG_110, pwm = true), 12.0))
        assertEquals("110° fan, calculated minimum 70 cm", boom(BoomSpec(FanAngle.DEG_110), 24.0))
    }

    @Test
    fun dropletProblemsAreWarnings() {
        val nozzles = NozzleSpec(NozzleSize.SIZE_02, pressureBar = 3.0)
        val spec = DropletSpec(enabled = true, labelMinimum = DropletSize.VERY_COARSE)
        val tooFine = spec.withNozzle(DropletSize.COARSE, nozzles)
        assertEquals(FoldSummary("Not checked"), SetupSummaries.droplets(DropletCheck.check(DropletSpec(), nozzles)))
        assertEquals(
            FoldSummary("Too fine for the product label", warning = true),
            SetupSummaries.droplets(DropletCheck.check(tooFine, nozzles)),
        )
    }
}
