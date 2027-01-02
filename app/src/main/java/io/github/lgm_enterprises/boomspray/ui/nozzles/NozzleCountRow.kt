package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.common.isLargeText
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget
import kotlinx.coroutines.delay

private val BUTTON_HEIGHT = 56.dp
private const val HOLD_MS = 500L
private const val REPEAT_MS = 200L

/** Nozzle count as number buttons. The arrows show other numbers, and tapping a number chooses it. */
@Composable
fun NozzleCountRow(count: Int, onCountChange: (Int) -> Unit) {
    var window by remember { mutableStateOf(CountWindow.holding(count)) }
    val focus = LocalFocusManager.current
    // The count can also change from outside, for example when another job opens.
    LaunchedEffect(count) { if (count !in window.numbers) window = CountWindow.holding(count) }
    Column(
        modifier = Modifier.tutorialTarget(TutorialTarget.NOZZLE_COUNT),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Says the chosen number too, because the arrows can move it out of sight.
        Text("Nozzle count: $count")
        Row(Modifier, Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
            ArrowButton("«", "Lower numbers", window.canGoDown) { window = window.down() }
            window.numbers.forEach { number ->
                CountButton(number, number == count, Modifier.weight(1f)) {
                    focus.clearFocus()
                    onCountChange(number)
                }
            }
            ArrowButton("»", "Higher numbers", window.canGoUp) { window = window.up() }
        }
    }
}

@Composable
private fun CountButton(number: Int, chosen: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val size = modifier.heightIn(min = BUTTON_HEIGHT).semantics { selected = chosen }
    val padding = PaddingValues(horizontal = 4.dp)
    // Smaller when the phone's text is large, so 100 still fits.
    val style = MaterialTheme.typography.let { if (isLargeText()) it.titleMedium else it.titleLarge }
    val label = @Composable {
        Text(number.toString(), style = style, fontWeight = FontWeight.Bold, maxLines = 1)
    }
    if (chosen) {
        Button(onClick, size, contentPadding = padding) { label() }
    } else {
        OutlinedButton(onClick, size, contentPadding = padding) { label() }
    }
}

/** Moves one set of numbers for each tap, or keeps moving while held, since a boom can have 100 nozzles. */
@Composable
private fun ArrowButton(symbol: String, description: String, enabled: Boolean, onStep: () -> Unit) {
    val touches = remember { MutableInteractionSource() }
    val pressed by touches.collectIsPressedAsState()
    val step by rememberUpdatedState(onStep)
    var held by remember { mutableStateOf(false) }
    // Stops the repeats as soon as the finger lifts. The pressed state changes slightly later.
    var released by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        held = false
        released = false
        if (!pressed) return@LaunchedEffect
        delay(HOLD_MS)
        while (!released) {
            held = true
            step()
            delay(REPEAT_MS)
        }
    }
    TextButton(
        // Letting go after holding also counts as a tap, which would move once more.
        onClick = {
            released = true
            if (held) held = false else onStep()
        },
        modifier = Modifier.heightIn(min = BUTTON_HEIGHT).widthIn(min = 48.dp),
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        interactionSource = touches,
    ) {
        Text(
            symbol,
            Modifier.clearAndSetSemantics { contentDescription = description },
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}
