package io.github.lgm_enterprises.boomspray.ui

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import kotlinx.coroutines.flow.drop

/**
 * Pager state kept in step with the selected tab:
 * - when [selected] changes in code, the pager slides to it;
 * - when the user swipes to another page, [onSelect] reports it and the keyboard closes.
 * Visible steps always start at Nozzles, so a page index equals the step's position.
 */
@Composable
fun rememberStepPagerState(steps: List<Step>, selected: Step, onSelect: (Step) -> Unit): PagerState {
    val target = steps.indexOf(selected).coerceAtLeast(0)
    val state = rememberPagerState(initialPage = target) { steps.size }
    val latestSteps by rememberUpdatedState(steps)
    val select by rememberUpdatedState(onSelect)
    val focus = LocalFocusManager.current
    // Set while a slide started in code is running, so its late "settled" reports are ignored.
    val autoScroll = remember { AutoScroll() }
    LaunchedEffect(target) {
        if (state.currentPage == target) return@LaunchedEffect
        val token = Any()
        autoScroll.token = token
        try {
            state.animateScrollToPage(target)
        } finally {
            if (autoScroll.token === token) autoScroll.token = null
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.settledPage }.drop(1).collect { page ->
            if (autoScroll.token != null) return@collect
            focus.clearFocus()
            latestSteps.getOrNull(page)?.let(select)
        }
    }
    return state
}

/** Marks the slide currently started in code; a plain holder, not observed by Compose. */
private class AutoScroll {
    var token: Any? = null
}

/** Swipeable pages, one per visible step. */
@Composable
fun StepPager(
    state: PagerState,
    steps: List<Step>,
    userScrollEnabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable (Step) -> Unit,
) {
    HorizontalPager(
        state = state,
        modifier = modifier,
        userScrollEnabled = userScrollEnabled,
        verticalAlignment = Alignment.Top,
        key = { page -> steps.getOrNull(page)?.ordinal ?: page },
    ) { page ->
        steps.getOrNull(page)?.let { content(it) }
    }
}
