package io.github.lgm_enterprises.boomspray.ui.common

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import io.github.lgm_enterprises.boomspray.ui.cleanNumber

/**
 * Text box for numbers, with an optional unit and help line. Opens the phone's number keyboard.
 * Characters that can't be part of a number are dropped as they are typed.
 * Moving into a filled box selects its number, so typing replaces it instead of adding to it.
 */
@Composable
fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    help: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    allowDecimal: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
) {
    var field by remember { mutableStateOf(endingAt(value)) }
    // The number can also change from outside, for example when another job opens.
    val shown = if (field.text == value) field else endingAt(value)
    SideEffect { if (field != shown) field = shown }
    var focused by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = shown,
        onValueChange = { new ->
            val changed = new.text != field.text
            field = cleaned(new, allowDecimal)
            if (changed) onValueChange(field.text)
        },
        modifier = modifier.onFocusChanged {
            if (it.isFocused && !focused) field = field.copy(selection = TextRange(0, field.text.length))
            focused = it.isFocused
        },
        enabled = enabled,
        label = { Text(label) },
        suffix = unit?.let { { Text(it) } },
        supportingText = (error ?: help)?.let { { Text(it) } },
        isError = error != null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = imeAction,
        ),
    )
}

/** [text] with the cursor after its last character. */
private fun endingAt(text: String) = TextFieldValue(text, TextRange(text.length))

private fun cleaned(typed: TextFieldValue, allowDecimal: Boolean): TextFieldValue {
    val text = cleanNumber(typed.text, allowDecimal)
    return if (text == typed.text) typed else endingAt(text)
}
