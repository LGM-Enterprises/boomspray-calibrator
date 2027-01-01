package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Text shown in one bubble, and which step it is. */
data class BubbleContent(val text: String, val number: Int, val total: Int) {
    val isFirst: Boolean get() = number == 1
    val isLast: Boolean get() = number == total
}

/** Keeps the bubble close to one size, so it doesn't jump about between steps. */
private const val MIN_LINES = 3

/** A rounded card with Skip, Back and Next buttons. */
@Composable
fun SpeechBubble(content: BubbleContent, buttons: TutorialMoves, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
            Text(
                content.text,
                style = MaterialTheme.typography.bodyLarge,
                minLines = MIN_LINES,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            Spacer(Modifier.height(8.dp))
            BubbleButtons(content, buttons)
        }
    }
}

@Composable
private fun BubbleButtons(content: BubbleContent, buttons: TutorialMoves) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!content.isLast) TextButton(onClick = buttons.onEnd) { Text("Skip") }
        Text(
            "${content.number} of ${content.total}",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            // At the largest text sizes there is little room left, and wrapping would stretch the bubble.
            maxLines = 1,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!content.isFirst) TextButton(onClick = buttons.onBack) { Text("Back") }
        Button(onClick = buttons.onNext) { Text(if (content.isLast) "Finish" else "Next") }
    }
}
