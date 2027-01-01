package io.github.lgm_enterprises.boomspray.ui.setup

import io.github.lgm_enterprises.boomspray.domain.model.BoomHeightResult
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.ui.AdditiveForm
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.common.FoldSummary
import io.github.lgm_enterprises.boomspray.ui.parseNonNegative

/** One-line summaries of the optional sections, shown while they are folded away. */
object SetupSummaries {

    fun additives(additives: List<AdditiveForm>): FoldSummary {
        val dosed = additives.withIndex().filter { (_, a) -> parseNonNegative(a.ml) != null }
        if (dosed.isEmpty()) return FoldSummary("None")
        val doses = dosed.joinToString { (i, a) -> "${a.name.ifBlank { "Additive ${i + 1}" }} ${a.ml} ml" }
        return FoldSummary("$doses per 100 L")
    }

    fun boomHeight(spec: BoomSpec, result: BoomHeightResult?): FoldSummary {
        val angle = spec.fanAngle ?: return FoldSummary("Choose the fan angle to see it")
        val fan = "${angle.degrees}° fan"
        val published = result?.publishedM
        return FoldSummary(
            when {
                result == null -> fan
                published == null -> "$fan, calculated minimum ${BoomText.cm(result.minimumM)}"
                spec.pwm -> "$fan, PWM, at least ${BoomText.cm(published)}"
                else -> "$fan, usual height ${BoomText.cm(published)}"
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
