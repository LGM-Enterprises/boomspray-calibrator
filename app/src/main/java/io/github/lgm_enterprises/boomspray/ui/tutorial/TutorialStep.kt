package io.github.lgm_enterprises.boomspray.ui.tutorial

import io.github.lgm_enterprises.boomspray.ui.progress.Step

/** Part of the screen that a tutorial step points at. PAGE is the whole page, for swiping, and has no arrow. */
enum class TutorialTarget { NONE, NOZZLE_COUNT, NOZZLE_SPEC, TIMER, READINGS, TABS, SETUP_FIELDS, TOTALS, PAGE, TOP_ACTIONS }

/** What is on screen during a step. [nozzleDetails] opens the nozzle details instead of showing the tests. */
data class TutorialScene(val page: Step, val nozzleDetails: Boolean = false)

/**
 * One bubble of the tutorial.
 * [scene] is set up first, whichever way the user came, or left as it is when null.
 * [act] then runs: animated the first time, or instantly (animate = false) when the user moves on
 * before it finishes, so the screen always ends in the same state.
 * [allowSwipe] lets touches through to the [target] so the user can try swiping.
 */
data class TutorialStep(
    val text: String,
    val scene: TutorialScene? = null,
    val target: TutorialTarget = TutorialTarget.NONE,
    val allowSwipe: Boolean = false,
    val act: suspend TutorialHost.(animate: Boolean) -> Unit = {},
) {
    suspend fun showScene(host: TutorialHost) {
        if (scene == null) return
        if (scene.page == Step.NOZZLES) host.openNozzleDetails(scene.nozzleDetails)
        host.showStep(scene.page)
    }

    suspend fun run(host: TutorialHost, animate: Boolean) {
        showScene(host)
        act(host, animate)
    }
}
