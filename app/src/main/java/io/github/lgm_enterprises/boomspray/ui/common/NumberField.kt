package io.github.lgm_enterprises.boomspray.ui.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * Text box for numbers, with an optional unit. Opens the phone's number keyboard. See [rememberNumberText].
 * With [onUnitClick], the unit is a button that changes it.
 */
@Composable
fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    error: String? = null,
    allowDecimal: Boolean = true,
    onUnitClick: (() -> Unit)? = null,
) {
    val text = rememberNumberText(value, allowDecimal, onValueChange)
    OutlinedTextField(
        value = text.shown,
        onValueChange = text.onChange,
        modifier = modifier.onFocusChanged(text.onFocus),
        label = { Text(label) },
        suffix = unit?.takeIf { onUnitClick == null }?.let { { Text(it) } },
        trailingIcon = onUnitClick?.let { { UnitButton(unit.orEmpty(), it) } },
        supportingText = error?.let { { Text(it) } },
        isError = error != null,
        singleLine = true,
        keyboardOptions = numberKeyboard(allowDecimal, ImeAction.Next),
    )
}

@Composable
private fun UnitButton(unit: String, onChange: () -> Unit) {
    TextButton(
        onClick = onChange,
        modifier = Modifier.semantics { onClick("change the unit", null) },
        contentPadding = PaddingValues(horizontal = 8.dp),
    ) { Text(unit, fontWeight = FontWeight.Bold) }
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
