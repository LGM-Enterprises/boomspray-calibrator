package io.github.lgm_enterprises.boomspray.ui.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties

/**
 * For a small button in or beside a text box. With a physical keyboard, Enter and Tab go past it to the next box.
 * Otherwise a second Enter would press the button. Touch, a mouse and screen readers can still use it.
 */
fun Modifier.skippedByKeyboard(): Modifier = focusProperties { canFocus = false }
