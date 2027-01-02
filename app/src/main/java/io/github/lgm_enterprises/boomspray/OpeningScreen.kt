package io.github.lgm_enterprises.boomspray

import androidx.core.splashscreen.SplashScreen

private const val FADE_MILLIS = 150L

/** Keeps the opening screen up until its animation has played, then fades it out and calls [onGone]. */
fun SplashScreen.letAnimationFinish(onGone: () -> Unit) = setOnExitAnimationListener { splash ->
    val wait = animationMillisLeft(
        startedAt = splash.iconAnimationStartMillis,
        duration = splash.iconAnimationDurationMillis,
        now = System.currentTimeMillis(),
    )
    splash.view.animate()
        .alpha(0f)
        .setStartDelay(wait)
        .setDuration(FADE_MILLIS)
        .withEndAction {
            splash.remove()
            onGone()
        }
}

/** Never more than [duration], even if the phone's clock changes while the app opens. */
fun animationMillisLeft(startedAt: Long, duration: Long, now: Long): Long =
    (startedAt + duration - now).coerceIn(0L, duration.coerceAtLeast(0L))
