package com.pgdiscovery.marketplace.core.ui.background

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.ComposeBaseTheme
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Figma splash `bg-layer` (node 32:1615) design canvas: 390 × 905.
 * Ellipse offsets/sizes match nodes 32:1616 / 32:1617 / 32:1618 exactly.
 */
private val DesignWidth = 390.dp
private val DesignHeight = 905.dp

private data class BrandEllipseSpec(
    @DrawableRes val drawableRes: Int,
    val size: Dp,
    val x: Dp,
    val y: Dp,
)

private val BrandEllipses = listOf(
    BrandEllipseSpec(
        drawableRes = R.drawable.bg_ellipse_primary,
        size = 470.dp,
        x = (-200).dp,
        y = (-220).dp,
    ),
    BrandEllipseSpec(
        drawableRes = R.drawable.bg_ellipse_accent,
        size = 240.dp,
        x = 280.dp,
        y = (-80).dp,
    ),
    BrandEllipseSpec(
        drawableRes = R.drawable.bg_ellipse_secondary,
        size = 220.dp,
        x = (-130).dp,
        y = 580.dp,
    ),
)

/**
 * Three imported Figma ellipses scaled from the 390×905 brand-stage canvas.
 * Circles stay circular (uniform width scale); vertical placement follows height fraction.
 */
@Composable
fun SplashBackground(
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize(),
    ) {
        val scaleX = maxWidth / DesignWidth
        val scaleY = maxHeight / DesignHeight

        BrandEllipses.forEach { ellipse ->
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
 * Root branded canvas: Figma `surface/subtle` fill + [SplashBackground] behind content.
 * Mount once at MainActivity so splash and every destination share the same atmosphere.
 */
@Composable
fun AppBrandedSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.appColors.surfaceSubtle),
    ) {
        SplashBackground()
        content()
    }
}

@AppComponentPreviews
@Composable
private fun AppBrandBackgroundPreview() {
    ComposeBaseTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.appColors.surfaceSubtle),
        ) {
            SplashBackground()
        }
    }
}
