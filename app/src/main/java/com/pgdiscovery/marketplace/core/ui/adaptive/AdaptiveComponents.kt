package com.pgdiscovery.marketplace.core.ui.adaptive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing

/**
 * Responsive container that arranges its content in a [Row] when wide space is available
 * (Medium or Expanded window width, such as unfolded foldables or tablets),
 * and stacks content in a [Column] when space is constrained (Compact phones/folded state).
 *
 * Avoids having to build separate layout hierarchies for phones and foldables.
 */
@Composable
fun AdaptiveRowColumn(
    modifier: Modifier = Modifier,
    windowSizeInfo: WindowSizeInfo = LocalWindowSizeInfo.current,
    forceColumn: Boolean = false,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(MaterialTheme.spacing.md),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(MaterialTheme.spacing.md),
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable AdaptiveRowColumnScope.() -> Unit,
) {
    val isRow = !forceColumn && !windowSizeInfo.isCompactWidth

    val scope = AdaptiveRowColumnScope(isRow = isRow)
    if (isRow) {
        Row(
            modifier = modifier,
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = verticalAlignment,
        ) {
            scope.content()
        }
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
        ) {
            scope.content()
        }
    }
}

class AdaptiveRowColumnScope(val isRow: Boolean)

/**
 * Convenience Text component that ensures text styles and sizing are managed cohesively
 * across window size classes while preserving accessibility and overflow safety.
 */
@Composable
fun AdaptiveText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}

/**
 * Adaptive modifier that acts as a foldable/tablet handle for components (such as buttons, cards,
 * and dialogs) without creating separate views or layouts.
 *
 * - On compact phones: Expands to [fillMaxWidth] for easy thumb reach.
 * - On foldables (unfolded) / tablets: Centers and constrains max width to [maxWidthOnWideScreen],
 *   preventing stretched CTAs and preventing items from crossing the physical hinge crease.
 */
fun Modifier.adaptiveComponentWidth(
    maxWidthOnWideScreen: Dp = 380.dp,
    compactFillMaxWidth: Boolean = true,
): Modifier = composed {
    val windowSize = LocalWindowSizeInfo.current
    if (windowSize.isCompactWidth) {
        if (compactFillMaxWidth) Modifier.fillMaxWidth() else Modifier
    } else {
        Modifier.widthIn(max = maxWidthOnWideScreen)
    }
}


