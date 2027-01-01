package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm

/** What the Nozzles tab can do. Nozzles are numbered from 0 here. */
data class NozzleActions(
    val onCountChange: (Int) -> Unit,
    val onSpecChange: (NozzleSpecForm) -> Unit,
    /** Opens (true) or closes the nozzle details. */
    val onSetupOpen: (Boolean) -> Unit,
    /** Changes the pressure to the next unit. */
    val onPressureUnit: () -> Unit,
    val onReadingChange: (Int, String) -> Unit,
    val onVoiceChange: (Boolean) -> Unit,
    val onStartTimer: (Int) -> Unit,
    val onStopTimer: () -> Unit,
    val onContinue: () -> Unit,
    /** Clears a request to put the cursor in a box. */
    val onFocusHandled: () -> Unit,
)

/**
 * What the Nozzles tab needs besides the job: the nozzle that should get the cursor, the voice setting,
 * and whether the nozzle details are open, which hides the nozzle tests.
 */
data class NozzleTabState(val focusOn: Int?, val voiceOn: Boolean, val setupOpen: Boolean)
