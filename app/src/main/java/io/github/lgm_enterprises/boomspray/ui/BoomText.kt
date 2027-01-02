package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.BoomHeightResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem

private const val CM_PER_M = 100

/** Wording for boom height and droplet size, shared by the Setup tab, the Results tab and the shared summary. */
object BoomText {

    /** A height in cm or inches. */
    fun height(metres: Double, system: UnitSystem): String =
        Format.amount(Measure.HEIGHT, metres * CM_PER_M, system).toString()

    /** The published height is "at least" for PWM booms and a usual setting for others. */
    fun publishedLabel(result: BoomHeightResult): String =
        if (result.spec.pwm) "GRDC minimum for PWM" else "Usual height (GRDC)"

    /** What to know before using the calculated height. */
    fun heightNote(result: BoomHeightResult): String = when {
        result.publishedM != null -> "Measure from the nozzles to the target: the crop canopy, stubble or ground."
        result.spec.pwm -> "PWM booms need more than the calculated minimum, and GRDC gives no figure for this " +
            "spacing and fan angle. Ask the nozzle or sprayer maker."
        else -> "The calculated minimum is theoretical. Booms are usually set a little higher to allow for " +
            "pressure, speed and wind."
    }

    fun dropletVerdict(result: DropletResult): String = when (result.status) {
        DropletStatus.INCOMPLETE -> "Choose both droplet sizes to check them."
        DropletStatus.RECHECK ->
            "The nozzle size, pressure or type has changed. " +
                "Check the nozzle maker's chart and choose the droplet size again."
        DropletStatus.TOO_FINE -> "Too fine for the product label. Use a coarser nozzle, or a lower pressure within the maker's range."
        DropletStatus.MEETS_LABEL -> "Meets the product label's droplet size."
    }

    /** Warning for the Results tab, or null when there is nothing to fix. */
    fun dropletWarning(result: DropletResult?): String? = when (result?.status) {
        DropletStatus.TOO_FINE -> "Droplets are too fine for the product label"
        DropletStatus.RECHECK -> "Droplet size needs checking again"
        else -> null
    }
}
