package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm
import io.github.lgm_enterprises.boomspray.ui.voice.RoundView

/** What the Nozzles tab can do. Nozzles are numbered from 0 here. */
data class NozzleActions(
    val onCountChange: (Int) -> Unit,
    val onSpecChange: (NozzleSpecForm) -> Unit,
    /** Opens (true) or closes the nozzle details. */
    val onSetupOpen: (Boolean) -> Unit,
    /** Changes the pressure to the next unit. */
    val onPressureUnit: () -> Unit,
    val onReadingChange: (Int, String) -> Unit,
    val onStartTimer: (Int) -> Unit,
    val onStopTimer: () -> Unit,
    /** Stops listening, so the reading can be typed. */
    val onStopListening: () -> Unit,
    val onContinue: () -> Unit,
    /** Clears a request to put the cursor in a box. */
    val onFocusHandled: () -> Unit,
)

/**
 * What the Nozzles tab needs besides the job: the nozzle that should get the cursor,
 * whether the nozzle details are open, which hides the nozzle tests,
 * what to show while listening for a reading, and whether the tutorial is running.
 */
data class NozzleTabState(val focusOn: Int?, val setupOpen: Boolean, val listening: RoundView?, val touring: Boolean)
