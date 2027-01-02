package io.github.lgm_enterprises.boomspray.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import io.github.lgm_enterprises.boomspray.ui.cleanNumber

/** What a number box shows, and what to do when it is typed in or gains or loses focus. */
class NumberText(
    val shown: TextFieldValue,
    val onChange: (TextFieldValue) -> Unit,
    val onFocus: (FocusState) -> Unit,
)

/**
 * Typing rules shared by every number box.
 * Characters that can't be part of a number are dropped as they are typed.
 * Moving into a filled box selects its number, so typing replaces it instead of adding to it.
 */
@Composable
fun rememberNumberText(value: String, allowDecimal: Boolean, onValueChange: (String) -> Unit): NumberText {
    var field by remember { mutableStateOf(endingAt(value)) }
    // The number can also change from outside, for example when another job opens.
    val shown = if (field.text == value) field else endingAt(value)
    SideEffect { if (field != shown) field = shown }
    var focused by remember { mutableStateOf(false) }
    return NumberText(
        shown = shown,
        onChange = { new ->
            val changed = new.text != field.text
            field = cleaned(new, allowDecimal)
            if (changed) onValueChange(field.text)
        },
        onFocus = {
            if (it.isFocused && !focused) field = field.copy(selection = TextRange(0, field.text.length))
            focused = it.isFocused
        },
    )
}

/** [text] with the cursor after its last character. */
private fun endingAt(text: String) = TextFieldValue(text, TextRange(text.length))

private fun cleaned(typed: TextFieldValue, allowDecimal: Boolean): TextFieldValue {
    val text = cleanNumber(typed.text, allowDecimal)
    return if (text == typed.text) typed else endingAt(text)
}
