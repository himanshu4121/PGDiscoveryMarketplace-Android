package com.pgdiscovery.marketplace.core.ui.modifiers

import android.graphics.BlurMaskFilter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applies a custom drop shadow according to Figma specifications:
 * - [shape]: Outline shape (e.g. CircleShape, RoundedCornerShape)
 * - [color]: Color of the shadow with alpha (e.g. #5B4BFF with 22% alpha)
 * - [blur]: Blur radius (corresponds to Figma "Blur")
 * - [offsetY]: Vertical offset (corresponds to Figma "Y")
 * - [offsetX]: Horizontal offset (corresponds to Figma "X")
 * - [spread]: Spread distance (corresponds to Figma "Spread", positive expands, negative insets)
 */
fun Modifier.dropShadow(
    shape: Shape,
    color: Color,
    blur: Dp = 0.dp,
    offsetY: Dp = 0.dp,
    offsetX: Dp = 0.dp,
    spread: Dp = 0.dp,
): Modifier = this.drawBehind {
    val spreadPx = spread.toPx()
    val shadowWidth = size.width + (spreadPx * 2f)
    val shadowHeight = size.height + (spreadPx * 2f)

    if (shadowWidth <= 0f || shadowHeight <= 0f) return@drawBehind

    val shadowSize = Size(shadowWidth, shadowHeight)
    val shadowOutline = shape.createOutline(
        size = shadowSize,
        layoutDirection = layoutDirection,
        density = this,
    )

    val paint = Paint().apply {
        this.color = color
    }

    val blurPx = blur.toPx()
    if (blurPx > 0f) {
        @Suppress("DEPRECATION")
        paint.asFrameworkPaint().maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
    }

    drawIntoCanvas { canvas ->
        canvas.save()
        canvas.translate(
            offsetX.toPx() - spreadPx,
            offsetY.toPx() - spreadPx,
        )
        when (shadowOutline) {
            is Outline.Rectangle -> canvas.drawRect(shadowOutline.rect, paint)
            is Outline.Rounded -> canvas.drawRoundRect(
                left = shadowOutline.roundRect.left,
                top = shadowOutline.roundRect.top,
                right = shadowOutline.roundRect.right,
                bottom = shadowOutline.roundRect.bottom,
                radiusX = shadowOutline.roundRect.topLeftCornerRadius.x,
                radiusY = shadowOutline.roundRect.topLeftCornerRadius.y,
                paint = paint,
            )
            is Outline.Generic -> canvas.drawPath(shadowOutline.path, paint)
        }
        canvas.restore()
    }
}
