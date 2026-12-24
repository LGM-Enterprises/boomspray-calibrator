package io.github.lgm_enterprises.boomspray.ui.keypad

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Time for the pad to slide in, so the box is scrolled into view above the pad, not behind it. */
private const val PAD_SETTLE_MS = 250L

/** What a text box needs to type with the number pad: put [modifier] on the box. */
class KeypadLink(val modifier: Modifier)

/**
 * Links a text box to the screen's number pad: focusing the box opens the pad on it, and leaving
 * the box (or removing it from the screen) closes the pad. The link does nothing when the screen
 * has no pad.
 */
@Composable
fun rememberKeypadLink(value: String, allowDecimal: Boolean, onValueChange: (String) -> Unit): KeypadLink {
    val keypad = LocalKeypad.current ?: return KeypadLink(Modifier)
    val latestValue by rememberUpdatedState(value)
    val latestChange by rememberUpdatedState(onValueChange)
    val id = remember { Any() }
    val bringer = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    DisposableEffect(keypad) { onDispose { keypad.close(id) } }
    val modifier = Modifier
        .bringIntoViewRequester(bringer)
        .onFocusChanged { state ->
            if (state.hasFocus) {
                keypad.open(KeypadTarget(id, allowDecimal, { latestValue }, { latestChange(it) }))
                scope.launch {
                    delay(PAD_SETTLE_MS)
                    bringer.bringIntoView()
                }
            } else {
                keypad.close(id)
            }
        }
    return KeypadLink(modifier)
}
