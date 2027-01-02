package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.DropletResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec

/** Compares the nozzle's droplet size category with the smallest one the product label allows. */
object DropletCheck {

    /** Null when the check is turned off. */
    fun check(droplets: DropletSpec, nozzles: NozzleSpec): DropletResult? =
        if (droplets.enabled) DropletResult(droplets, status(droplets, nozzles)) else null

    private fun status(droplets: DropletSpec, nozzles: NozzleSpec): DropletStatus {
        val nozzle = droplets.nozzle ?: return DropletStatus.INCOMPLETE
        val minimum = droplets.labelMinimum ?: return DropletStatus.INCOMPLETE
        // Filling in a type or model that was blank doesn't change the nozzle.
        val typeChanged = droplets.chosenType != null && droplets.chosenType != nozzles.type
        val modelChanged = droplets.chosenModel != null && droplets.chosenModel != nozzles.model
        val changed = typeChanged || modelChanged || droplets.chosenSize != nozzles.size ||
            droplets.chosenPressureBar != nozzles.pressureBar
        return when {
            changed -> DropletStatus.RECHECK
            nozzle < minimum -> DropletStatus.TOO_FINE
            else -> DropletStatus.MEETS_LABEL
        }
    }
}
