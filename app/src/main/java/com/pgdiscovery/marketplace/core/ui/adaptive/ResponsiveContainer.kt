package com.pgdiscovery.marketplace.core.ui.adaptive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Standard content max-width constraints for adaptive layouts.
 * Prevents UI from stretching awkwardly on foldable inner displays, tablets, and desktop windows.
 */
object AppContentWidth {
    val Compact: Dp = Dp.Unspecified
    /** Optimal readable width for portrait-first screens on foldables / tablets (~phone width). */
    val PortraitPhoneMax: Dp = 580.dp
    /** Optimal width for grid or medium-density screens. */
    val Medium: Dp = 840.dp
    /** Maximum width for large expanded dashboards. */
    val Expanded: Dp = 1200.dp
}

/**
 * Strategy for constraining content width on wide screens (foldables, tablets, landscape).
 */
enum class ContainerWidthMode {
    /**
     * Strictest portrait constraint (~580dp). Perfect for screens built for portrait mode
     * so that text, forms, and single-column lists remain beautiful and compact when opened on a foldable.
     */
    PortraitBounded,

    /**
     * Balanced width (~840dp on medium, 1200dp on expanded). Best for grids and catalogs.
     */
    GridBounded,

    /**
     * Full width, no constraint applied.
     */
    FullWidth,
}

fun WindowSizeInfo.contentMaxWidth(mode: ContainerWidthMode = ContainerWidthMode.GridBounded): Dp = when (mode) {
    ContainerWidthMode.PortraitBounded -> when (widthSizeClass) {
        AppWindowWidthSizeClass.Compact -> AppContentWidth.Compact
        AppWindowWidthSizeClass.Medium,
        AppWindowWidthSizeClass.Expanded -> AppContentWidth.PortraitPhoneMax
    }
    ContainerWidthMode.GridBounded -> when (widthSizeClass) {
        AppWindowWidthSizeClass.Compact -> AppContentWidth.Compact
        AppWindowWidthSizeClass.Medium -> AppContentWidth.Medium
        AppWindowWidthSizeClass.Expanded -> AppContentWidth.Expanded
    }
    ContainerWidthMode.FullWidth -> Dp.Unspecified
}

/**
 * Wraps content and automatically centers it with a max-width constraint when opened on foldables or tablets.
 * Ensures portrait-designed UI never stretches into ugly, unreadable wide horizontal layouts.
 */
@Composable
fun ResponsiveContainer(
    windowSizeInfo: WindowSizeInfo = LocalWindowSizeInfo.current,
    modifier: Modifier = Modifier,
    mode: ContainerWidthMode = ContainerWidthMode.GridBounded,
    gutterColor: Color = Color.Transparent,
    contentAlignment: Alignment = Alignment.TopCenter,
    content: @Composable BoxScope.() -> Unit,
) {
    val maxWidth = windowSizeInfo.contentMaxWidth(mode)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (windowSizeInfo.isFoldableOrTablet && gutterColor != Color.Transparent) {
                    Modifier.background(gutterColor)
                } else {
                    Modifier
                }
            ),
        contentAlignment = contentAlignment,
    ) {
        Box(
            modifier = if (maxWidth == Dp.Unspecified) {
                Modifier.fillMaxWidth()
            } else {
                Modifier
                    .widthIn(max = maxWidth)
                    .fillMaxWidth()
            },
            content = content,
        )
    }
}

/**
 * Drop-in container for any screen built for portrait mode.
 * On phones, it behaves as a normal full-width container.
 * On foldables, tablets, and landscape, it centers the screen within a max phone-like width (580dp)
 * so buttons, dialogs, and text remain proportionally styled.
 */
@Composable
fun PortraitContainer(
    modifier: Modifier = Modifier,
    windowSizeInfo: WindowSizeInfo = LocalWindowSizeInfo.current,
    gutterColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    content: @Composable BoxScope.() -> Unit,
) {
    ResponsiveContainer(
        windowSizeInfo = windowSizeInfo,
        modifier = modifier.fillMaxSize(),
        mode = ContainerWidthMode.PortraitBounded,
        gutterColor = gutterColor,
        content = content,
    )
}
