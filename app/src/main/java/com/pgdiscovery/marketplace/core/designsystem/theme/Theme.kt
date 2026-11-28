package com.pgdiscovery.marketplace.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.ui.adaptive.ProvideWindowSizeInfo
import com.pgdiscovery.marketplace.core.ui.adaptive.WindowSizeInfo
import com.pgdiscovery.marketplace.core.ui.adaptive.rememberWindowSizeInfo

val AppTransparent: Color = Color.Transparent

/**
 * Standard Material 3 theme supporting light, dark, and dynamic theming on Android 12+,
 * with automatic spacing and typography scaling for foldables and large screens.
 *
 * Color pipeline:
 * `colors.xml` (palette + brand seeds) → `md_theme_*` tokens → ColorScheme / AppColors → UI
 *
 * To change the app primary color globally, update `brand_primary` (or `indigo_500`) in colors.xml.
 */
@Composable
fun ComposeBaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    windowSizeInfo: WindowSizeInfo = rememberWindowSizeInfo(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme(
            primary = colorResource(R.color.md_theme_dark_primary),
            onPrimary = colorResource(R.color.md_theme_dark_on_primary),
            primaryContainer = colorResource(R.color.md_theme_dark_primary_container),
            onPrimaryContainer = colorResource(R.color.md_theme_dark_on_primary_container),
            secondary = colorResource(R.color.md_theme_dark_secondary),
            onSecondary = colorResource(R.color.md_theme_dark_on_secondary),
            secondaryContainer = colorResource(R.color.md_theme_dark_secondary_container),
            onSecondaryContainer = colorResource(R.color.md_theme_dark_on_secondary_container),
            tertiary = colorResource(R.color.md_theme_dark_tertiary),
            onTertiary = colorResource(R.color.md_theme_dark_on_tertiary),
            tertiaryContainer = colorResource(R.color.md_theme_dark_tertiary_container),
            onTertiaryContainer = colorResource(R.color.md_theme_dark_on_tertiary_container),
            background = colorResource(R.color.md_theme_dark_background),
            onBackground = colorResource(R.color.md_theme_dark_on_background),
            surface = colorResource(R.color.md_theme_dark_surface),
            onSurface = colorResource(R.color.md_theme_dark_on_surface),
            surfaceVariant = colorResource(R.color.md_theme_dark_surface_variant),
            onSurfaceVariant = colorResource(R.color.md_theme_dark_on_surface_variant),
            surfaceTint = colorResource(R.color.md_theme_dark_surface_tint),
            inverseSurface = colorResource(R.color.md_theme_dark_inverse_surface),
            inverseOnSurface = colorResource(R.color.md_theme_dark_inverse_on_surface),
            inversePrimary = colorResource(R.color.md_theme_dark_inverse_primary),
            outline = colorResource(R.color.md_theme_dark_outline),
            outlineVariant = colorResource(R.color.md_theme_dark_outline_variant),
            error = colorResource(R.color.md_theme_dark_error),
            onError = colorResource(R.color.md_theme_dark_on_error),
            errorContainer = colorResource(R.color.md_theme_dark_error_container),
            onErrorContainer = colorResource(R.color.md_theme_dark_on_error_container),
            scrim = colorResource(R.color.md_theme_dark_scrim),
            surfaceBright = colorResource(R.color.md_theme_dark_surface_bright),
            surfaceDim = colorResource(R.color.md_theme_dark_surface_dim),
            surfaceContainer = colorResource(R.color.md_theme_dark_surface_container),
            surfaceContainerHigh = colorResource(R.color.md_theme_dark_surface_container_high),
            surfaceContainerHighest = colorResource(R.color.md_theme_dark_surface_container_highest),
            surfaceContainerLow = colorResource(R.color.md_theme_dark_surface_container_low),
            surfaceContainerLowest = colorResource(R.color.md_theme_dark_surface_container_lowest),
        )
        else -> lightColorScheme(
            primary = colorResource(R.color.md_theme_light_primary),
            onPrimary = colorResource(R.color.md_theme_light_on_primary),
            primaryContainer = colorResource(R.color.md_theme_light_primary_container),
            onPrimaryContainer = colorResource(R.color.md_theme_light_on_primary_container),
            secondary = colorResource(R.color.md_theme_light_secondary),
            onSecondary = colorResource(R.color.md_theme_light_on_secondary),
            secondaryContainer = colorResource(R.color.md_theme_light_secondary_container),
            onSecondaryContainer = colorResource(R.color.md_theme_light_on_secondary_container),
            tertiary = colorResource(R.color.md_theme_light_tertiary),
            onTertiary = colorResource(R.color.md_theme_light_on_tertiary),
            tertiaryContainer = colorResource(R.color.md_theme_light_tertiary_container),
            onTertiaryContainer = colorResource(R.color.md_theme_light_on_tertiary_container),
            background = colorResource(R.color.md_theme_light_background),
            onBackground = colorResource(R.color.md_theme_light_on_background),
            surface = colorResource(R.color.md_theme_light_surface),
            onSurface = colorResource(R.color.md_theme_light_on_surface),
            surfaceVariant = colorResource(R.color.md_theme_light_surface_variant),
            onSurfaceVariant = colorResource(R.color.md_theme_light_on_surface_variant),
            surfaceTint = colorResource(R.color.md_theme_light_surface_tint),
            inverseSurface = colorResource(R.color.md_theme_light_inverse_surface),
            inverseOnSurface = colorResource(R.color.md_theme_light_inverse_on_surface),
            inversePrimary = colorResource(R.color.md_theme_light_inverse_primary),
            outline = colorResource(R.color.md_theme_light_outline),
            outlineVariant = colorResource(R.color.md_theme_light_outline_variant),
            error = colorResource(R.color.md_theme_light_error),
            onError = colorResource(R.color.md_theme_light_on_error),
            errorContainer = colorResource(R.color.md_theme_light_error_container),
            onErrorContainer = colorResource(R.color.md_theme_light_on_error_container),
            scrim = colorResource(R.color.md_theme_light_scrim),
            surfaceBright = colorResource(R.color.md_theme_light_surface_bright),
            surfaceDim = colorResource(R.color.md_theme_light_surface_dim),
            surfaceContainer = colorResource(R.color.md_theme_light_surface_container),
            surfaceContainerHigh = colorResource(R.color.md_theme_light_surface_container_high),
            surfaceContainerHighest = colorResource(R.color.md_theme_light_surface_container_highest),
            surfaceContainerLow = colorResource(R.color.md_theme_light_surface_container_low),
            surfaceContainerLowest = colorResource(R.color.md_theme_light_surface_container_lowest),
        )
    }

    val appColors = if (darkTheme) darkAppColors() else lightAppColors()

    val spacing = remember(windowSizeInfo.widthSizeClass) {
        adaptiveSpacing(windowSizeInfo.widthSizeClass)
    }
    val typography = remember(windowSizeInfo.widthSizeClass) {
        adaptiveTypography(windowSizeInfo.widthSizeClass)
    }

    ProvideWindowSizeInfo(windowSizeInfo = windowSizeInfo) {
        CompositionLocalProvider(
            LocalAppSpacing provides spacing,
            LocalAppColors provides appColors,
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = typography,
                shapes = AppShapes,
                content = content,
            )
        }
    }
}
