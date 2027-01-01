package io.github.lgm_enterprises.boomspray.ui.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The smallest height that is easy to tap. */
private val MIN_HEIGHT = 48.dp
private val SPACE_ABOVE_TEXT = 12.dp

/** Height shared by a [CompactNumberField] and the buttons around it. It grows with large text. */
@Composable
fun compactHeight(): Dp {
    val line = with(LocalDensity.current) { MaterialTheme.typography.bodyLarge.lineHeight.toDp() }
    // With very large text, the half of the label inside the box needs more space above the number.
    return maxOf(MIN_HEIGHT, maxOf(SPACE_ABOVE_TEXT, labelOverhang()) + line + SPACE_ABOVE_TEXT)
}

/** The space above a text box's border, which is half the height of the label in it. */
@Composable
fun labelOverhang(): Dp = with(LocalDensity.current) { MaterialTheme.typography.bodySmall.lineHeight.toDp() } / 2

/**
 * A [NumberField] whose unit changes when tapped, as low as the buttons beside it.
 * Material's own text box can't be made this low without cutting off the number.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompactNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    unit: String,
    onUnitClick: () -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    val text = rememberNumberText(value, allowDecimal = true, onValueChange)
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    BasicTextField(
        value = text.shown,
        onValueChange = text.onChange,
        modifier = modifier
            .onFocusChanged(text.onFocus)
            .semantics { if (error != null) error(error) }
            .padding(top = labelOverhang())
            .heightIn(min = compactHeight()),
        textStyle = LocalTextStyle.current.copy(color = scheme.onSurface),
        cursorBrush = SolidColor(if (error != null) scheme.error else scheme.primary),
        visualTransformation = LabelInBorder,
        keyboardOptions = numberKeyboard(allowDecimal = true, ImeAction.Next),
        interactionSource = source,
        singleLine = true,
    ) { box -> CompactBox(text.shown.text, label, error, source, box) { UnitButton(unit, onUnitClick) } }
}

/** Material's border, label and error line around the number. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactBox(
    value: String,
    label: String,
    error: String?,
    source: MutableInteractionSource,
    box: @Composable () -> Unit,
    unit: @Composable () -> Unit,
) {
    OutlinedTextFieldDefaults.DecorationBox(
        value = value,
        innerTextField = box,
        enabled = true,
        singleLine = true,
        visualTransformation = LabelInBorder,
        interactionSource = source,
        isError = error != null,
        label = { Text(label) },
        trailingIcon = unit,
        supportingText = error?.let { { Text(it) } },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = SPACE_ABOVE_TEXT),
    )
}
