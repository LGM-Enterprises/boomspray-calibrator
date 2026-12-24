package io.github.lgm_enterprises.boomspray.ui.keypad

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.R

private val KEY_HEIGHT = 52.dp
private val KEY_GAP = 6.dp
private val NO_PADDING = PaddingValues(0.dp)

/**
 * Slides the number pad in at the bottom of the screen while a number box is being typed into.
 * The Back button, the hide key and leaving the box all close it.
 */
@Composable
fun KeypadDock(modifier: Modifier = Modifier) {
    val keypad = LocalKeypad.current ?: return
    val focus = LocalFocusManager.current
    BackHandler(enabled = keypad.isOpen) { focus.clearFocus() }
    AnimatedVisibility(keypad.isOpen, modifier, enter = expandVertically(), exit = shrinkVertically()) {
        NumberPad(keypad)
    }
}

/** Phone-style pad: digits, decimal point, backspace, clear, hide and Next. */
@Composable
private fun NumberPad(keypad: KeypadController) {
    val focus = LocalFocusManager.current
    val allowDecimal = keypad.target?.allowDecimal ?: true
    val press = keypad::press
    Surface(Modifier.fillMaxWidth(), tonalElevation = 6.dp) {
        Column(Modifier.padding(KEY_GAP), verticalArrangement = Arrangement.spacedBy(KEY_GAP)) {
            KeyRow {
                DigitKeys("123", press)
                IconKey(painterResource(R.drawable.ic_backspace), "Delete") { press(EditKey.Backspace) }
            }
            KeyRow {
                DigitKeys("456", press)
                TextKey("Clear") { press(EditKey.Clear) }
            }
            KeyRow {
                DigitKeys("789", press)
                IconKey(rememberVectorPainter(Icons.Filled.KeyboardArrowDown), "Hide number pad") { focus.clearFocus() }
            }
            KeyRow {
                TextKey(".", enabled = allowDecimal) { press(EditKey.Decimal) }
                DigitKeys("0", press)
                NextKey { if (!focus.moveFocus(FocusDirection.Next)) focus.clearFocus() }
            }
        }
    }
}

@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KEY_GAP), content = content)
}

@Composable
private fun RowScope.DigitKeys(digits: String, press: (EditKey) -> Unit) {
    digits.forEach { digit -> TextKey(digit.toString()) { press(EditKey.Digit(digit)) } }
}

@Composable
private fun RowScope.TextKey(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    FilledTonalButton(onClick, Modifier.weight(1f).height(KEY_HEIGHT), enabled, contentPadding = NO_PADDING) {
        Text(label, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun RowScope.IconKey(icon: Painter, label: String, onClick: () -> Unit) {
    OutlinedButton(onClick, Modifier.weight(1f).height(KEY_HEIGHT), contentPadding = NO_PADDING) {
        Icon(icon, label)
    }
}

/** Moves to the next box, like the phone keyboard's Next key. Two keys wide. */
@Composable
private fun RowScope.NextKey(onClick: () -> Unit) {
    Button(onClick, Modifier.weight(2f).height(KEY_HEIGHT), contentPadding = NO_PADDING) {
        Text("Next", style = MaterialTheme.typography.titleMedium)
    }
}
