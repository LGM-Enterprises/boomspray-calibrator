package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.compose.ui.geometry.Rect

/** Pixel sizes used to place the bubble. [barRoom] is kept free below it, for a page's main button and an arrow. */
data class BubbleSpace(val screenHeight: Int, val margin: Int, val barRoom: Int, val bottomInset: Int)

/** Top edge (px) for a bubble of [height]. Its bottom edge, where the buttons are, is the same for every step. */
fun bubbleTop(height: Int, space: BubbleSpace): Int =
    (space.screenHeight - space.bottomInset - space.barRoom - height).coerceAtLeast(space.margin)

/** A straight arrow at [x], from the bubble's edge to its tip (px). */
data class PointerArrow(val x: Float, val from: Float, val tip: Float)

/**
 * Arrow from the [bubble] to the [target] above or below it, or null when there is nothing to point at.
 * It is at least [shortest] long upwards, so it ends inside a target that the bubble partly covers.
 */
fun pointerArrow(target: Rect?, bubble: Rect, shortest: Float): PointerArrow? {
    if (target == null || target.isEmpty || bubble.width <= shortest * 2) return null
    val x = target.center.x.coerceIn(bubble.left + shortest, bubble.right - shortest)
    return when {
        target.top >= bubble.bottom -> PointerArrow(x, bubble.bottom, target.top)
        target.top <= bubble.top - shortest -> PointerArrow(x, bubble.top, minOf(target.bottom, bubble.top - shortest))
        else -> null
    }
}
