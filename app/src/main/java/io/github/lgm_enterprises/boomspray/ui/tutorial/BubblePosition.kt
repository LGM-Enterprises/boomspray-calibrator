package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.compose.ui.geometry.Rect

/** Pixel sizes used to place a bubble on screen. */
data class BubbleSpace(val screenHeight: Int, val margin: Int, val gap: Int, val bottomInset: Int)

/**
 * Top edge (px) for a bubble of [height] next to [target].
 * Falls back to the centre when the target is unknown, and always stays on screen.
 */
fun bubbleTop(placement: BubblePlacement, target: Rect?, height: Int, space: BubbleSpace): Int {
    val centre = (space.screenHeight - height) / 2
    val top = when (placement) {
        BubblePlacement.CENTER -> centre
        BubblePlacement.BOTTOM -> space.screenHeight - space.bottomInset - space.margin - height
        BubblePlacement.BELOW_TARGET -> target?.let { it.bottom.toInt() + space.gap } ?: centre
        BubblePlacement.ABOVE_TARGET -> target?.let { it.top.toInt() - space.gap - height } ?: centre
    }
    val maxTop = (space.screenHeight - height - space.margin).coerceAtLeast(space.margin)
    return top.coerceIn(space.margin, maxTop)
}

/** Pointer for the bubble, or null when it isn't next to a target. */
fun bubbleTail(placement: BubblePlacement, target: Rect?, bubbleLeft: Int): BubbleTail? {
    if (target == null) return null
    val x = target.center.x - bubbleLeft
    return when (placement) {
        BubblePlacement.BELOW_TARGET -> BubbleTail(up = true, x = x)
        BubblePlacement.ABOVE_TARGET -> BubbleTail(up = false, x = x)
        else -> null
    }
}
