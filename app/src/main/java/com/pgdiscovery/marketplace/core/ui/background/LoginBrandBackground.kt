package com.pgdiscovery.marketplace.core.ui.background

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Figma Login canvas (node 27:1518): 390 × 844.
 * Ellipse placement matches:
 * - Top ellipse 41:236 → (-70, -120) / 280
 * - Lower brand arc 46:213 → (240, 650) / 300
 */

private val LoginDesignWidth = 390.dp
private val LoginDesignHeight = 844.dp

private data class LoginEllipseSpec(
    val drawableRes: Int,
    val size: Dp,
    val x: Dp,
    val y: Dp,
)

private val LoginEllipses = listOf(
    LoginEllipseSpec(
        drawableRes = R.drawable.iv_top_ellips,
        size = 280.dp,
        x = (-60).dp,
        y = (-80).dp,
    ),
    LoginEllipseSpec(
        drawableRes = R.drawable.iv_lower_ellip_ring,
        size = 300.dp,
        x = 110.dp,
        y = 600.dp,
    ),
)
private val NavEllipses = listOf(
    LoginEllipseSpec(
        drawableRes = R.drawable.iv_top_ellips,
        size = 280.dp,
        x = (-60).dp,
        y = (-80).dp,
    ),
    LoginEllipseSpec(
        drawableRes = R.drawable.iv_lower_ellip_ring,
        size = 300.dp,
        x = 125.dp,
        y = 600.dp,
    ),
)

/**
 * Decorative brand ellipses scaled from the 390×844 Figma frame.
 * Used by login ([LoginBrandedSurface]) and, with [isFromNav], only on the five
 * bottom-nav roots (Home, Customers, Sales, Inventory, More) via the Main Graph shell.
 * Do not compose this on nested / full-screen destinations.
 * Drawn edge-to-edge so arcs can extend under system bars.
 */
@Composable
fun LoginBrandBackground(
    modifier: Modifier = Modifier,
    isFromNav: Boolean = false,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val scaleX = maxWidth / LoginDesignWidth
        val scaleY = maxHeight / LoginDesignHeight
        val ellipses = if (isFromNav) {
            NavEllipses
        } else {
            LoginEllipses
        }
        ellipses.forEach { ellipse ->
            Image(
                painter = painterResource(ellipse.drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = ellipse.x * scaleX,
                        y = ellipse.y * scaleY,
                    )
                    .size(ellipse.size * scaleX),
            )
        }
    }
}

/**
 * Login canvas: Figma `surface/page` (#F8F8FC → [appColors.surfaceBase]) + login ellipses.
 */
@Composable
fun LoginBrandedSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.appColors.surfaceBase),
    ) {
        LoginBrandBackground()
        content()
    }
}

@AppComponentPreviews
@Composable
private fun LoginBrandBackgroundPreview() {
    AppBasePreview {
        LoginBrandedSurface {}
    }
}
