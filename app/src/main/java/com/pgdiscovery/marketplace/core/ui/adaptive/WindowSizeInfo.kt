package com.pgdiscovery.marketplace.core.ui.adaptive

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.window.core.layout.WindowSizeClass

/**
 * App-facing window size snapshot from official WindowSizeClass breakpoints.
 * Prefer this over device-type checks or LocalConfiguration width hacks.
 */
@Immutable
data class WindowSizeInfo(
    val widthSizeClass: AppWindowWidthSizeClass,
    val heightSizeClass: AppWindowHeightSizeClass,
    val widthDp: Int,
    val heightDp: Int,
) {
    val isCompactWidth: Boolean get() = widthSizeClass == AppWindowWidthSizeClass.Compact
    val isMediumWidth: Boolean get() = widthSizeClass == AppWindowWidthSizeClass.Medium
    val isExpandedOrLargerWidth: Boolean
        get() = widthSizeClass >= AppWindowWidthSizeClass.Expanded

    /**
     * True when the app is running on an unfolded foldable, tablet, or desktop window.
     */
    val isFoldableOrTablet: Boolean
        get() = isMediumWidth || isExpandedOrLargerWidth

    /**
     * True when the window width exceeds window height.
     */
    val isLandscape: Boolean
        get() = widthDp > heightDp
}

enum class AppWindowWidthSizeClass {
    Compact,
    Medium,
    Expanded,
}

enum class AppWindowHeightSizeClass {
    Compact,
    Medium,
    Expanded,
}

/**
 * CompositionLocal providing [WindowSizeInfo] throughout the UI hierarchy.
 */
val LocalWindowSizeInfo = compositionLocalOf {
    WindowSizeInfo(
        widthSizeClass = AppWindowWidthSizeClass.Compact,
        heightSizeClass = AppWindowHeightSizeClass.Medium,
        widthDp = 360,
        heightDp = 640,
    )
}

@Composable
fun ProvideWindowSizeInfo(
    windowSizeInfo: WindowSizeInfo = rememberWindowSizeInfo(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalWindowSizeInfo provides windowSizeInfo,
        content = content,
    )
}

@Composable
fun rememberWindowSizeInfo(): WindowSizeInfo {
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val sizeClass = adaptiveInfo.windowSizeClass
    return WindowSizeInfo(
        widthSizeClass = sizeClass.toAppWidthSizeClass(),
        heightSizeClass = sizeClass.toAppHeightSizeClass(),
        widthDp = sizeClass.minWidthDp,
        heightDp = sizeClass.minHeightDp,
    )
}

private fun WindowSizeClass.toAppWidthSizeClass(): AppWindowWidthSizeClass = when {
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) ->
        AppWindowWidthSizeClass.Expanded
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) ->
        AppWindowWidthSizeClass.Medium
    else -> AppWindowWidthSizeClass.Compact
}

private fun WindowSizeClass.toAppHeightSizeClass(): AppWindowHeightSizeClass = when {
    isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND) ->
        AppWindowHeightSizeClass.Expanded
    isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND) ->
        AppWindowHeightSizeClass.Medium
    else -> AppWindowHeightSizeClass.Compact
}
