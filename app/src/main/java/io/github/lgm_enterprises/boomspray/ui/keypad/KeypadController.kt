package io.github.lgm_enterprises.boomspray.ui.keypad

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The box the number pad is typing into.
 * [read] and [write] always reach the box's latest text, so the pad never edits an old copy.
 */
class KeypadTarget(
    val id: Any,
    val allowDecimal: Boolean,
    val read: () -> String,
    val write: (String) -> Unit,
)

/** Tracks which box, if any, the number pad is typing into. The pad shows while there is one. */
@Stable
class KeypadController {
    var target by mutableStateOf<KeypadTarget?>(null)
        private set

    val isOpen: Boolean get() = target != null

    fun open(target: KeypadTarget) {
        this.target = target
    }

    /** Closes the pad, but only if it is still typing into box [id]. */
    fun close(id: Any) {
        if (target?.id == id) target = null
    }

    fun press(key: EditKey) {
        val box = target ?: return
        box.write(applyKey(box.read(), key, box.allowDecimal))
    }
}

/** The screen's number pad. Null (for example in previews) means boxes use the phone's keyboard. */
val LocalKeypad = staticCompositionLocalOf<KeypadController?> { null }
