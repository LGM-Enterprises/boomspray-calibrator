package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

/** Where each highlightable part of the screen is, in window coordinates. */
@Stable
class TutorialTargets {
    private val bounds = mutableStateMapOf<TutorialTarget, Rect>()

    operator fun get(target: TutorialTarget): Rect? = bounds[target]

    operator fun set(target: TutorialTarget, rect: Rect) {
        if (bounds[target] != rect) bounds[target] = rect
    }
}

val LocalTutorialTargets = staticCompositionLocalOf<TutorialTargets?> { null }

/** Records this element's position so the tutorial can highlight it. */
fun Modifier.tutorialTarget(target: TutorialTarget): Modifier = composed {
    val targets = LocalTutorialTargets.current
    if (targets == null) Modifier else Modifier.onGloballyPositioned { targets[target] = it.boundsInRoot() }
}
