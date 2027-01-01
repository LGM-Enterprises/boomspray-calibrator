package io.github.lgm_enterprises.boomspray.ui.tutorial

/** Part of the screen a tutorial bubble points at. */
enum class TutorialTarget { NONE, NOZZLE_COUNT, NOZZLE_SPEC, TIMER, TABS, PAGE, TOP_ACTIONS }

/** Where the speech bubble sits. */
enum class BubblePlacement { CENTER, BOTTOM, BELOW_TARGET, ABOVE_TARGET }

/**
 * One bubble of the tutorial.
 * [act] runs when the bubble appears: animated the first time, or instantly (animate = false)
 * when the user taps Next before it finishes, so the screen always ends in the same state.
 * [allowSwipe] lets touches through to the [target] so the user can try swiping.
 */
data class TutorialStep(
    val text: String,
    val placement: BubblePlacement,
    val target: TutorialTarget = TutorialTarget.NONE,
    val allowSwipe: Boolean = false,
    val act: suspend TutorialHost.(animate: Boolean) -> Unit = {},
)
