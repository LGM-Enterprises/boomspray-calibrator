package io.github.lgm_enterprises.boomspray.ui.tutorial

import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.progress.Step

/** What the tutorial can do to the app while it demonstrates each step. */
interface TutorialHost {
    /** Opens the temporary example job. Does nothing if it is already open. */
    suspend fun beginDemo()

    fun setNozzleCount(count: Int)

    fun setNozzleSpec(spec: NozzleSpecForm)

    /** Opens the nozzle details, or closes them, which shows the nozzle tests. */
    fun openNozzleDetails(open: Boolean)

    fun setReading(index: Int, text: String)

    fun setSetup(field: SetupField, text: String)

    fun setBoom(boom: BoomSpec)

    fun setAdditiveMl(index: Int, text: String)

    /** Waits until [step] is visible, then slides the pages to it. */
    suspend fun showStep(step: Step)

    /** Animated: runs the timer fast and waits for it to end. Not animated: stops it. */
    suspend fun runTimer(animate: Boolean)
}
