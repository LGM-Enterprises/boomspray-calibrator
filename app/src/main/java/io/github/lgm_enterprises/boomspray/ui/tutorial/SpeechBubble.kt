package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Which way the bubble's pointer faces, and how far across the bubble it sits (px). */
data class BubbleTail(val up: Boolean, val x: Float)

/** Text and buttons shown in one bubble. */
data class BubbleContent(val text: String, val number: Int, val total: Int) {
    val isLast: Boolean get() = number == total
}

private val TAIL_HEIGHT = 10.dp
private val TAIL_HALF_WIDTH = 10.dp

/** A rounded card with a small pointer towards the highlighted item, and Skip / Next buttons. */
@Composable
fun SpeechBubble(
    content: BubbleContent,
    tail: BubbleTail?,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(modifier) {
        if (tail?.up == true) Tail(tail, color)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = color,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            BubbleBody(content, onNext, onSkip)
        }
        if (tail?.up == false) Tail(tail, color)
    }
}

@Composable
private fun BubbleBody(content: BubbleContent, onNext: () -> Unit, onSkip: () -> Unit) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
        Text(
            content.text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!content.isLast) TextButton(onClick = onSkip) { Text("Skip tutorial") }
            Spacer(Modifier.weight(1f))
            Text(
                "${content.number} of ${content.total}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onNext) { Text(if (content.isLast) "Finish" else "Next") }
        }
    }
}

/** Small triangle pointing up or down at [BubbleTail.x]. */
@Composable
private fun Tail(tail: BubbleTail, color: Color) {
    Canvas(Modifier.fillMaxWidth().height(TAIL_HEIGHT)) {
        val half = TAIL_HALF_WIDTH.toPx()
        val x = tail.x.coerceIn(half * 2, size.width - half * 2)
        val path = Path().apply {
            if (tail.up) {
                moveTo(x, 0f)
                lineTo(x + half, size.height)
                lineTo(x - half, size.height)
            } else {
                moveTo(x - half, 0f)
                lineTo(x + half, 0f)
                lineTo(x, size.height)
            }
            close()
        }
        drawPath(path, color)
    }
}
