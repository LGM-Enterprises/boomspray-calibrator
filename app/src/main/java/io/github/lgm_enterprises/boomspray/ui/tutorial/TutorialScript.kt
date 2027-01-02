package io.github.lgm_enterprises.boomspray.ui.tutorial

import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.FanAngle
import io.github.lgm_enterprises.boomspray.domain.model.NozzleModel
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import kotlinx.coroutines.delay

/** The first-launch tour: eleven bubbles that fill in an example job and explain each part. */
object TutorialScript {
    const val DEMO_NOZZLES = 6

    /** Size 02 at 3 bar is rated at 790 ml/min. */
    val SPEC = NozzleSpecForm(
        size = NozzleSize.SIZE_02,
        pressure = "3",
        type = NozzleModel.TEEJET_AIXR.type,
        model = NozzleModel.TEEJET_AIXR,
    )

    /** Nozzle 2 is about 11% under the rated flow. It is near the top so no bubble covers its red chip. */
    val READINGS = listOf("810", "700", "802", "788", "815", "795")

    /** A 6-nozzle, 3 m boom at about 94 L/ha over 50 ha: one full tank and a part tank. */
    val SETUP = listOf(
        SetupField.TANK to "3000",
        SetupField.WIDTH to "3",
        SetupField.SPEED to "10",
        SetupField.AREA to "50",
        SetupField.CHEM_RATE to "1.5",
    )

    /** 3 m over 6 nozzles is 50 cm spacing. */
    val BOOM = BoomSpec(FanAngle.DEG_110)

    /** Doses for the example job's two additives (EnviroDye, Spreadwet), ml per 100 L. */
    val ADDITIVE_ML = listOf("100", "50")

    /** Slow enough to follow. Next skips the rest. */
    private const val TYPE_MS = 180L
    private const val BETWEEN_MS = 500L
    private const val PAUSE_MS = 800L
    private const val SWIPE_PAUSE_MS = 900L

    private val DETAILS = TutorialScene(Step.NOZZLES, nozzleDetails = true)
    private val TESTS = TutorialScene(Step.NOZZLES)

    private val nozzleSteps: List<TutorialStep> = listOf(
        TutorialStep(
            "Welcome to Boomspray Calibrator. This quick tour fills in an example job to show how it works.",
        ) { beginDemo() },
        TutorialStep(
            "Set how many nozzles are on your boom. Tap a number, or the arrows to see lower or higher ones.",
            DETAILS,
            TutorialTarget.NOZZLE_COUNT,
        ) { animate -> pause(animate); setNozzleCount(DEMO_NOZZLES) },
        TutorialStep(
            "Pick your nozzle size, pressure and type, and a tip says if the pressure suits the nozzle. " +
                "Tap the pressure's unit to change it. The spray nozzle chart shows the rated flows.",
            DETAILS,
            TutorialTarget.NOZZLE_SPEC,
        ) { animate -> pause(animate); setNozzleSpec(SPEC) },
        TutorialStep(
            "Tap here, then hold a jug under the nozzle for 1 minute. It beeps when time is up, and you type in " +
                "what you caught. Options, under About, has spoken prompts and voice input.",
            TESTS,
            TutorialTarget.TIMER,
        ) { animate -> runTimer(animate); type(animate, READINGS[0]) { setReading(0, it) } },
        TutorialStep(
            "Each reading is compared with the rated flow. A tick means within ${SPEC.limit.percent}%. " +
                "Red or amber means clean or replace that nozzle.",
            TESTS,
            TutorialTarget.READINGS,
        ) { animate -> pause(animate); fillReadings(animate) },
        TutorialStep(
            "Nozzle 2 is outside the ${SPEC.limit.percent}% limit, so Nozzles shows a warning. " +
                "With every nozzle filled in, Setup is unlocked.",
            TESTS,
            TutorialTarget.TABS,
        ),
    )

    private val laterSteps: List<TutorialStep> = listOf(
        TutorialStep(
            "Fill in your sprayer and paddock details. Further down, tap Additives, Boom height or Droplet size " +
                "to open them.",
            TutorialScene(Step.SETUP),
            TutorialTarget.SETUP_FIELDS,
        ) { animate -> pause(animate); fillSetup(animate) },
        TutorialStep(
            "Results shows the paddock totals first, then the mix for each full tank and the final part tank.",
            TutorialScene(Step.RESULTS),
            TutorialTarget.TOTALS,
        ),
        TutorialStep(
            "Swipe left or right to move between tabs. Try it now. After the tour you can also tap the tab names.",
            TutorialScene(Step.RESULTS),
            TutorialTarget.PAGE,
            allowSwipe = true,
        ) { animate -> if (animate) swipeDemo() },
        TutorialStep(
            "Saved jobs keeps your jobs. Share sends the results. About has the options, privacy policy and " +
                "replays this tour.",
            target = TutorialTarget.TOP_ACTIONS,
        ),
        TutorialStep("You're ready. Your first job is empty and waiting."),
    )

    val steps: List<TutorialStep> = nozzleSteps + laterSteps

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
        delay(BETWEEN_MS)
    }

    private suspend fun TutorialHost.fillReadings(animate: Boolean) {
        READINGS.forEachIndexed { i, value ->
            if (i > 0) type(animate, value) { setReading(i, it) }
        }
    }

    private suspend fun TutorialHost.fillSetup(animate: Boolean) {
        SETUP.forEach { (field, value) -> type(animate, value) { setSetup(field, it) } }
        setBoom(BOOM)
        // Folded away, so there is nothing to watch.
        ADDITIVE_ML.forEachIndexed { i, value -> setAdditiveMl(i, value) }
    }

    private suspend fun TutorialHost.swipeDemo() {
        delay(SWIPE_PAUSE_MS)
        showStep(Step.SETUP)
        delay(SWIPE_PAUSE_MS)
        showStep(Step.RESULTS)
    }
}
