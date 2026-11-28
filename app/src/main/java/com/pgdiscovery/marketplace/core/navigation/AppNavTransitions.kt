package com.pgdiscovery.marketplace.core.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset

/**
 * Shared Navigation 3 screen transitions for the Main Graph.
 *
 * Forward (push): new screen slides in from the right; previous slides out to the left.
 * Backward (pop / predictive back): previous slides in from the left; current slides out to the right.
 */
object AppNavTransitions {
    private const val DurationMillis = 300

    private val animationSpec = tween<IntOffset>(
        durationMillis = DurationMillis,
        easing = FastOutSlowInEasing,
    )

    /** Instant swap — used when switching bottom-navigation tabs (no stack push/pop). */
    val None: ContentTransform =
        EnterTransition.None togetherWith ExitTransition.None

    /** Forward navigation: Right In + Left Out. */
    val Forward: ContentTransform =
        slideInHorizontally(
            animationSpec = animationSpec,
            initialOffsetX = { fullWidth -> fullWidth },
        ) togetherWith slideOutHorizontally(
            animationSpec = animationSpec,
            targetOffsetX = { fullWidth -> -fullWidth },
        )

    /** Backward navigation: Left In + Right Out. */
    val Backward: ContentTransform =
        slideInHorizontally(
            animationSpec = animationSpec,
            initialOffsetX = { fullWidth -> -fullWidth },
        ) togetherWith slideOutHorizontally(
            animationSpec = animationSpec,
            targetOffsetX = { fullWidth -> fullWidth },
        )
}
