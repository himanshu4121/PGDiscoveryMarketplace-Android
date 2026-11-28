package com.pgdiscovery.marketplace.core.designsystem.theme

import android.util.Log
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.core.ui.adaptive.AppWindowWidthSizeClass

/**
 * Standard 4dp/8dp grid spacing tokens.
 */
@Immutable
data class Spacing(
    val none: Dp = 0.dp,
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp,
    val xxxl: Dp = 64.dp,
)

/**
 * Default spacing for compact screens (phones and folded foldable devices).
 */
val CompactSpacing = Spacing(
    none = 0.dp,
    xxs = 2.dp,
    xs = 4.dp,
    sm = 8.dp,
    md = 16.dp,
    lg = 24.dp,
    xl = 32.dp,
    xxl = 48.dp,
    xxxl = 64.dp,
)

/**
 * Proportionally scaled spacing for unfolded foldables and wider screen formats,
 * giving elements natural breathing room without requiring custom screen layouts.
 */
val FoldableExpandedSpacing = Spacing(
    none = 0.dp,
    xxs = 3.dp,
    xs = 6.dp,
    sm = 12.dp,
    md = 20.dp,
    lg = 28.dp,
    xl = 40.dp,
    xxl = 56.dp,
    xxxl = 72.dp,
)

private const val DESIGN_WIDTH_DP = 390f

private const val MAX_SCALE = 1.15f

@Composable
@ReadOnlyComposable
fun responsiveDp(dp: Dp): Dp {
    val screenWidth = LocalConfiguration.current.screenWidthDp

    val scale = (screenWidth / DESIGN_WIDTH_DP)
        .coerceAtMost(MAX_SCALE)

    return (dp.value * scale).dp
}
/**
 * Selects the optimal spacing set automatically based on window width size class.
 */
fun adaptiveSpacing(widthSizeClass: AppWindowWidthSizeClass): Spacing = when (widthSizeClass) {
    AppWindowWidthSizeClass.Compact -> CompactSpacing
    AppWindowWidthSizeClass.Medium,
    AppWindowWidthSizeClass.Expanded -> FoldableExpandedSpacing
}

val LocalAppSpacing = staticCompositionLocalOf { CompactSpacing }

/**
 * Extension property for accessing adaptive spacing tokens via MaterialTheme.
 * Base tokens from [LocalAppSpacing] are scaled to the current screen width.
 */
val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() {
        val base = LocalAppSpacing.current

        val spacing = Spacing(
            none = responsiveDp(base.none),
            xxs = responsiveDp(base.xxs),
            xs = responsiveDp(base.xs),
            sm = responsiveDp(base.sm),
            md = responsiveDp(base.md),
            lg = responsiveDp(base.lg),
            xl = responsiveDp(base.xl),
            xxl = responsiveDp(base.xxl),
            xxxl = responsiveDp(base.xxxl),
        )

//        Log.d(
//            "ResponsiveSpacing",
//            """
//            Base:
//            none=${base.none}
//            xxs=${base.xxs}
//            xs=${base.xs}
//            sm=${base.sm}
//            md=${base.md}
//            lg=${base.lg}
//            xl=${base.xl}
//            xxl=${base.xxl}
//            xxxl=${base.xxxl}
//
//            Responsive:
//            none=${spacing.none}
//            xxs=${spacing.xxs}
//            xs=${spacing.xs}
//            sm=${spacing.sm}
//            md=${spacing.md}
//            lg=${spacing.lg}
//            xl=${spacing.xl}
//            xxl=${spacing.xxl}
//            xxxl=${spacing.xxxl}
//            """.trimIndent()
//        )

        return spacing
    }

/**
 * Static convenience object preserving backward compatibility with existing code.
 */
object AppSpacing {
    val None = 0.dp
    val Xxs = 2.dp
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 16.dp
    val Lg = 24.dp
    val Xl = 32.dp
    val Xxl = 48.dp
    val Xxxl = 64.dp
}
