package io.github.lgm_enterprises.boomspray.ui.common

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

/** Text box for numbers, with an optional unit. Opens the phone's number keyboard. See [rememberNumberText]. */
@Composable
fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    error: String? = null,
    allowDecimal: Boolean = true,
) {
    val text = rememberNumberText(value, allowDecimal, onValueChange)
    OutlinedTextField(
        value = text.shown,
        onValueChange = text.onChange,
        modifier = modifier.onFocusChanged(text.onFocus),
        label = { Text(label) },
        suffix = unit?.let { { Text(it) } },
        supportingText = error?.let { { Text(it) } },
        isError = error != null,
        singleLine = true,
        keyboardOptions = numberKeyboard(allowDecimal, ImeAction.Next),
    )
}

fun numberKeyboard(allowDecimal: Boolean, imeAction: ImeAction): KeyboardOptions = KeyboardOptions(
    keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number,
    imeAction = imeAction,
)

/** Makes the keyboard's Done key leave the box as well as closing the keyboard. */
@Composable
fun leaveOnDone(): KeyboardActions {
    val focus = LocalFocusManager.current
    return KeyboardActions(onDone = { focus.clearFocus() })
}
