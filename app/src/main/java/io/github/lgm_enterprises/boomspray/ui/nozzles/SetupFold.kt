package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.common.blockTouches

/** Everything that moves when the nozzle details open or close takes this long, so it moves as one. */
private const val FOLD_MS = 300

/** Changes between the nozzle details and their summary. One fades into the other as the card changes height. */
@Composable
fun SetupFold(open: Boolean, details: @Composable () -> Unit, summary: @Composable () -> Unit) {
    AnimatedContent(
        targetState = open,
        transitionSpec = {
            fadeIn(tween(FOLD_MS)) togetherWith fadeOut(tween(FOLD_MS)) using SizeTransform { _, _ -> tween(FOLD_MS) }
        },
        label = "Nozzle details",
    ) { isOpen -> Box(steadyTouches()) { if (isOpen) details() else summary() } }
}

/** The nozzle tests. They only fade, because the card above already moves them as it changes height. */
@Composable
fun TestsFade(visible: Boolean, content: @Composable ColumnScope.() -> Unit) {
    AnimatedVisibility(visible, enter = fadeIn(tween(FOLD_MS)), exit = fadeOut(tween(FOLD_MS))) {
        // The space above is part of the tests, so that it comes and goes with them.
        Column(
            modifier = steadyTouches().padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

/** The bar under the page, which rises into place. */
@Composable
fun BarRise(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible,
        enter = fadeIn(tween(FOLD_MS)) + expandVertically(tween(FOLD_MS)),
        exit = fadeOut(tween(FOLD_MS)) + shrinkVertically(tween(FOLD_MS)),
    ) { Box(steadyTouches()) { content() } }
}

/** Ignores touches while this comes or goes, so a quick second tap can't press something that is still moving. */
private fun AnimatedVisibilityScope.steadyTouches(): Modifier =
    if (transition.currentState == transition.targetState) Modifier else Modifier.blockTouches()
