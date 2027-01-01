package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm

/** What the Nozzles tab can do. Nozzles are numbered from 0 here. */
data class NozzleActions(
    val onCountChange: (Int) -> Unit,
    val onSpecChange: (NozzleSpecForm) -> Unit,
    val onReadingChange: (Int, String) -> Unit,
    /** The user has typed a reading and moved on from its box. */
    val onReadingDone: (Int) -> Unit,
    val onVoiceChange: (Boolean) -> Unit,
    val onStartTimer: (Int) -> Unit,
    val onStopTimer: () -> Unit,
    val onContinue: () -> Unit,
    /** Clears a request to put the cursor in a box. */
    val onFocusHandled: () -> Unit,
)

/** What the Nozzles tab needs besides the job: the nozzle that should get the cursor, and the voice setting. */
data class NozzleTabState(val focusOn: Int?, val voiceOn: Boolean)
