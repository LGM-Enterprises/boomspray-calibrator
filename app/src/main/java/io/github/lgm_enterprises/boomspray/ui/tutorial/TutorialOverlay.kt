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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val SCRIM = Color.Black.copy(alpha = 0.5f)
private val HIGHLIGHT_PAD = 4.dp
private val HIGHLIGHT_RADIUS = 12.dp

/** A page's main button bar, with space above it for an arrow. */
private val BAR_ROOM = 112.dp
private val SHORTEST_ARROW = 24.dp
private val ARROW_HEAD = 14.dp

/**
 * Full-screen layer for one tutorial step: dims everything except the [target], blocks touches
 * (except on the target when [TutorialStep.allowSwipe]) and shows the speech bubble with an arrow to the target.
 */
@Composable
fun TutorialOverlay(
    step: TutorialStep,
    content: BubbleContent,
    target: Rect?,
    buttons: TutorialMoves,
) {
    Box(Modifier.fillMaxSize()) {
        Scrim(target)
        if (step.allowSwipe && target != null) BlockOutside(target) else Box(Modifier.fillMaxSize().blockTouches())
        if (step.allowSwipe && target != null) SwipeArrows(target)
        BubbleLayout(target.takeIf { step.target != TutorialTarget.PAGE }) { SpeechBubble(content, buttons) }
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

/** Arrows sliding left and right above the bubble, to suggest a swipe. */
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
            IntOffset((target.center.x - half + shift * move).roundToInt(), (target.top + target.height / 4 - half / 2).roundToInt())
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(40.dp), tint = Color.White)
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(40.dp), tint = Color.White)
    }
}

/** Places the bubble by [bubbleTop] and draws an arrow from it to [target]. */
@Composable
private fun BubbleLayout(target: Rect?, bubble: @Composable () -> Unit) {
    val density = LocalDensity.current
    val margin = with(density) { 16.dp.roundToPx() }
    val barRoom = with(density) { BAR_ROOM.roundToPx() }
    val bottomInset = WindowInsets.navigationBars.getBottom(density)
    var place by remember { mutableStateOf(Rect.Zero) }
    Canvas(Modifier.fillMaxSize()) {
        pointerArrow(target, place, SHORTEST_ARROW.toPx())?.let { drawPointer(it) }
    }
    Layout(
        content = { Box(Modifier.onGloballyPositioned { place = it.boundsInParent() }) { bubble() } },
        modifier = Modifier.fillMaxSize(),
    ) { measurables, c ->
        val width = (c.maxWidth - margin * 2).coerceAtLeast(0)
        val placeable = measurables.first().measure(Constraints(maxWidth = width, maxHeight = c.maxHeight))
        val top = bubbleTop(placeable.height, BubbleSpace(c.maxHeight, margin, barRoom, bottomInset))
        layout(c.maxWidth, c.maxHeight) { placeable.place(margin, top) }
    }
}

private fun DrawScope.drawPointer(arrow: PointerArrow) {
    val head = ARROW_HEAD.toPx()
    val back = if (arrow.tip < arrow.from) head else -head
    val tip = Offset(arrow.x, arrow.tip)
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(tip.x - head * 0.7f, tip.y + back)
        lineTo(tip.x + head * 0.7f, tip.y + back)
        close()
    }
    drawLine(Color.White, Offset(arrow.x, arrow.from), Offset(arrow.x, arrow.tip + back), strokeWidth = 4.dp.toPx())
    drawPath(path, Color.White)
}

/** Swallows every touch on this element so nothing underneath reacts. */
private fun Modifier.blockTouches(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
    }
}
