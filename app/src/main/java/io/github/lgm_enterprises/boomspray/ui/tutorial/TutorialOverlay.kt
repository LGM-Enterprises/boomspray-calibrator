package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val SCRIM = Color.Black.copy(alpha = 0.5f)
private val HIGHLIGHT_PAD = 4.dp
private val HIGHLIGHT_RADIUS = 12.dp

/**
 * Full-screen layer for one tutorial step: dims everything except the [target], blocks touches
 * (except on the target when [TutorialStep.allowSwipe]) and shows the speech bubble.
 */
@Composable
fun TutorialOverlay(
    step: TutorialStep,
    content: BubbleContent,
    target: Rect?,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Scrim(target)
        if (step.allowSwipe && target != null) BlockOutside(target) else Box(Modifier.fillMaxSize().blockTouches())
        if (step.allowSwipe && target != null) SwipeArrows(target)
        BubbleLayout(step.placement, target) { tail ->
            SpeechBubble(content, tail, onNext, onSkip)
        }
    }
}

/** Dark layer with a rounded hole and white outline around [target]. */
@Composable
private fun Scrim(target: Rect?) {
    Canvas(Modifier.fillMaxSize()) {
        val hole = target?.inflate(HIGHLIGHT_PAD.toPx())
        val radius = CornerRadius(HIGHLIGHT_RADIUS.toPx())
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(0f, 0f, size.width, size.height))
            hole?.let { addRoundRect(RoundRect(it, radius)) }
        }
        drawPath(path, SCRIM)
        hole?.let {
            drawRoundRect(Color.White, it.topLeft, it.size, radius, style = Stroke(2.dp.toPx()))
        }
    }
}

/** Blocks touches above and below [target] (which spans the full width) and lets them through on it. */
@Composable
private fun BlockOutside(target: Rect) {
    val density = LocalDensity.current
    val top = with(density) { target.top.toDp() }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(top).blockTouches())
        Box(Modifier.fillMaxSize().offset { IntOffset(0, target.bottom.roundToInt()) }.blockTouches())
    }
}

/** Arrows sliding left and right in the middle of [target], to suggest a swipe. */
@Composable
private fun SwipeArrows(target: Rect) {
    val shift by rememberInfiniteTransition(label = "swipe").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "shift",
    )
    val density = LocalDensity.current
    val move = with(density) { 24.dp.toPx() }
    val half = with(density) { 40.dp.toPx() }
    Row(
        Modifier.offset {
            IntOffset((target.center.x - half + shift * move).roundToInt(), (target.center.y - half / 2).roundToInt())
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(40.dp), tint = Color.White)
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(40.dp), tint = Color.White)
    }
}

/** Measures the bubble, then places it by [bubbleTop] with a pointer from [bubbleTail]. */
@Composable
private fun BubbleLayout(placement: BubblePlacement, target: Rect?, bubble: @Composable (BubbleTail?) -> Unit) {
    val density = LocalDensity.current
    val margin = with(density) { 16.dp.roundToPx() }
    val gap = with(density) { 4.dp.roundToPx() }
    val bottomInset = WindowInsets.navigationBars.getBottom(density)
    val tail = bubbleTail(placement, target, margin)
    Layout(content = { bubble(tail) }, modifier = Modifier.fillMaxSize()) { measurables, c ->
        val width = (c.maxWidth - margin * 2).coerceAtLeast(0)
        val placeable = measurables.first().measure(Constraints(maxWidth = width, maxHeight = c.maxHeight))
        val space = BubbleSpace(c.maxHeight, margin, gap, bottomInset)
        val top = bubbleTop(placement, target, placeable.height, space)
        layout(c.maxWidth, c.maxHeight) { placeable.place(margin, top) }
    }
}

/** Swallows every touch on this element so nothing underneath reacts. */
private fun Modifier.blockTouches(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
    }
}
