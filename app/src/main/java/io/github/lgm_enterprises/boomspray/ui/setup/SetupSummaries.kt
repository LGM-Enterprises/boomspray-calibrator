package io.github.lgm_enterprises.boomspray.ui.setup

import io.github.lgm_enterprises.boomspray.domain.model.BoomHeightResult
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.AdditiveForm
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.common.FoldSummary
import io.github.lgm_enterprises.boomspray.ui.parseNonNegative

/** One-line summaries of the optional sections, shown while they are folded away. */
object SetupSummaries {

    fun additives(additives: List<AdditiveForm>, system: UnitSystem): FoldSummary {
        val dosed = additives.withIndex().filter { (_, a) -> parseNonNegative(a.ml) != null }
        if (dosed.isEmpty()) return FoldSummary("None")
        val doses = dosed.joinToString { (i, a) -> "${a.name.ifBlank { "Additive ${i + 1}" }} ${a.ml} ${Measure.DOSE.unit(system).label}" }
        return FoldSummary("$doses per ${doseVolume(system)}")
    }

    /** How much spray an additive's dose is for. */
    fun doseVolume(system: UnitSystem): String = if (system == UnitSystem.US) "100 gal" else "100 L"

    fun boomHeight(spec: BoomSpec, result: BoomHeightResult?, system: UnitSystem): FoldSummary {
        val angle = spec.fanAngle ?: return FoldSummary("Choose the fan angle to see it")
        val fan = "${angle.degrees}° fan"
        val published = result?.publishedM
        return FoldSummary(
            when {
                result == null -> fan
                published == null -> "$fan, calculated minimum ${BoomText.height(result.minimumM, system)}"
                spec.pwm -> "$fan, PWM, at least ${BoomText.height(published, system)}"
                else -> "$fan, usual height ${BoomText.height(published, system)}"
            },
        )
    }

    /** [result] is null when the check is turned off. */
    fun droplets(result: DropletResult?): FoldSummary = when (result?.status) {
        null -> FoldSummary("Not checked")
        DropletStatus.INCOMPLETE -> FoldSummary("Choose both droplet sizes")
        DropletStatus.MEETS_LABEL -> FoldSummary("Meets the product label")
        DropletStatus.TOO_FINE -> FoldSummary("Too fine for the product label", warning = true)
        DropletStatus.RECHECK -> FoldSummary("Needs checking again", warning = true)
    }
}
