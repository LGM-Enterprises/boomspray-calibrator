package io.github.lgm_enterprises.boomspray.ui.tutorial

import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.FanAngle
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import kotlinx.coroutines.delay

/** The first-launch tour: eleven bubbles that fill in an example job and explain each part. */
object TutorialScript {
    const val DEMO_NOZZLES = 6

    /** Size 02 at 3 bar is rated at 790 ml/min. */
    val SPEC = NozzleSpecForm(size = NozzleSize.SIZE_02, pressure = "3", type = NozzleType.LOW_PRESSURE_AI)

    /** Nozzle 2 is about 11% under the rated flow. It is near the top so no bubble covers its red chip. */
    val READINGS = listOf("810", "700", "802", "788", "815", "795")

    /** A 6-nozzle, 3 m boom at about 94 L/ha over 50 ha: one full tank and a part tank. */
    val SETUP = listOf(
        SetupField.TANK to "3000",
        SetupField.WIDTH to "3",
        SetupField.CHEM_RATE to "1.5",
        SetupField.AREA to "50",
        SetupField.SPEED to "10",
    )

    /** 3 m over 6 nozzles is 50 cm spacing. */
    val BOOM = BoomSpec(FanAngle.DEG_110)

    /** Doses for the example job's two additives (EnviroDye, Spreadwet), ml per 100 L. */
    val ADDITIVE_ML = listOf("100", "50")

    private const val TYPE_MS = 70L
    private const val PAUSE_MS = 400L
    private const val SWIPE_PAUSE_MS = 900L

    val steps: List<TutorialStep> = listOf(
        TutorialStep(
            "Welcome to Boomspray Calibrator. This quick tour fills in an example job to show " +
                "how it works. It takes about a minute.",
            BubblePlacement.CENTER,
        ) { beginDemo() },
        TutorialStep(
            "Set how many nozzles are on your boom. Tap a number, or the arrows to see lower or higher ones.",
            BubblePlacement.BELOW_TARGET,
            TutorialTarget.NOZZLE_COUNT,
        ) { animate -> pause(animate); setNozzleCount(DEMO_NOZZLES) },
        TutorialStep(
            "Choose your nozzle size, enter the pressure and pick the nozzle type to see if the pressure suits it. " +
                "Tap the blue unit to change it. Flow chart shows the rated flow for every size. Done shows the nozzle tests.",
            BubblePlacement.BELOW_TARGET,
            TutorialTarget.NOZZLE_SPEC,
        ) { animate ->
            pause(animate)
            setNozzleSpec(SPEC)
            // Only when moving on, because this hides the boxes being explained.
            if (!animate) showNozzleTests()
        },
        TutorialStep(
            "Tap here, then hold a jug under the nozzle. After 1 minute it beeps and vibrates, and you " +
                "type in what you caught. It also beeps for the last 2 seconds. " +
                "Options, under About, has the spoken prompts and voice input.",
            BubblePlacement.ABOVE_TARGET,
            TutorialTarget.TIMER,
        ) { animate -> runTimer(animate); type(animate, READINGS[0]) { setReading(0, it) } },
        TutorialStep(
            "Each reading is compared with the rated flow for that size and pressure. A tick means within " +
                "${SPEC.limit.percent}%. Red or amber means clean or replace that nozzle.",
            BubblePlacement.BOTTOM,
        ) { animate -> fillReadings(animate) },
        TutorialStep(
            "Nozzle 2 is outside the ${SPEC.limit.percent}% limit, so Nozzles shows a warning. " +
                "With every nozzle filled in, Setup is unlocked.",
            BubblePlacement.BELOW_TARGET,
            TutorialTarget.TABS,
        ),
        TutorialStep(
            "Fill in your sprayer and paddock details. Further down, tap Additives, Boom height or Droplet size " +
                "to open them.",
            BubblePlacement.BOTTOM,
        ) { animate -> showStep(Step.SETUP); fillSetup(animate) },
        TutorialStep(
            "Results shows the mix for each full tank first, then the final part tank and the " +
                "paddock totals.",
            BubblePlacement.BOTTOM,
        ) { showStep(Step.RESULTS) },
        TutorialStep(
            "Swipe left or right to move between tabs. Try it now. After the tour you can also tap the tab names.",
            BubblePlacement.BOTTOM,
            TutorialTarget.PAGE,
            allowSwipe = true,
        ) { animate -> if (animate) swipeDemo() },
        TutorialStep(
            "Saved jobs keeps your jobs. Share sends the results. About has the voice options, privacy policy and " +
                "replays this tour.",
            BubblePlacement.BELOW_TARGET,
            TutorialTarget.TOP_ACTIONS,
        ),
        TutorialStep("You're ready. Your first job is empty and waiting.", BubblePlacement.CENTER),
    )

    private suspend fun pause(animate: Boolean) {
        if (animate) delay(PAUSE_MS)
    }

    /** Types [text] one character at a time, or sets it at once when not animating. */
    private suspend fun type(animate: Boolean, text: String, set: (String) -> Unit) {
        if (!animate) return set(text)
        for (length in 1..text.length) {
            set(text.take(length))
            delay(TYPE_MS)
        }
    }

    private suspend fun TutorialHost.fillReadings(animate: Boolean) {
        READINGS.forEachIndexed { i, value ->
            if (i > 0) type(animate, value) { setReading(i, it) }
        }
    }

    private suspend fun TutorialHost.fillSetup(animate: Boolean) {
        SETUP.forEach { (field, value) -> type(animate, value) { setSetup(field, it) } }
        setBoom(BOOM)
        ADDITIVE_ML.forEachIndexed { i, value -> type(animate, value) { setAdditiveMl(i, it) } }
    }

    private suspend fun TutorialHost.swipeDemo() {
        delay(SWIPE_PAUSE_MS)
        showStep(Step.SETUP)
        delay(SWIPE_PAUSE_MS)
        showStep(Step.RESULTS)
    }
}
