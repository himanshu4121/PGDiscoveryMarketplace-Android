package com.pgdiscovery.marketplace.core.ui.preview

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.pgdiscovery.marketplace.core.designsystem.theme.ComposeBaseTheme
import com.pgdiscovery.marketplace.core.ui.background.AppBrandedSurface

/**
 * Centralized MultiPreview annotation for full app screens.
 *
 * Automatically previews across:
 * 1. Standard Compact Phone (Light Theme)
 * 2. Standard Compact Phone (Dark Theme)
 * 3. Unfolded Foldable device (Wide display verification)
 * 4. Tablet device (Large display verification)
 *
 * Use this annotation on screen preview composables:
 * ```kotlin
 * @AppScreenPreviews
 * @Composable
 * private fun MyScreenPreview() {
 *     AppBasePreview {
 *         MyScreenContent(...)
 *     }
 * }
 * ```
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(
    name = "1. Phone - Light",
    group = "Screens",
    device = Devices.PHONE,
    showBackground = true,
)
@Preview(
    name = "2. Phone - Dark",
    group = "Screens",
    device = Devices.PHONE,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Preview(
    name = "3. Foldable (Unfolded)",
    group = "Screens",
    device = Devices.FOLDABLE,
    showBackground = true,
)
@Preview(
    name = "4. Tablet",
    group = "Screens",
    device = Devices.TABLET,
    showBackground = true,
)
annotation class AppScreenPreviews

/**
 * Centralized MultiPreview annotation for reusable UI components (Cards, Buttons, TopBars, etc.).
 *
 * Automatically previews components in both Light and Dark themes:
 * ```kotlin
 * @AppComponentPreviews
 * @Composable
 * private fun MyComponentPreview() {
 *     AppBasePreview {
 *         MyComponent(...)
 *     }
 * }
 * ```
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(
    name = "Light Theme",
    group = "Components",
    showBackground = true,
)
@Preview(
    name = "Dark Theme",
    group = "Components",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
annotation class AppComponentPreviews

/**
 * Centralized MultiPreview annotation specifically for testing responsive layouts across devices.
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "Phone", group = "Devices", device = Devices.PHONE, showBackground = true)
@Preview(name = "Foldable", group = "Devices", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "Tablet", group = "Devices", device = Devices.TABLET, showBackground = true)
annotation class AppDevicePreviews

/**
 * Common base preview wrapper function for all Compose previews in the application.
 *
 * Guarantees that:
 * - The UI is wrapped in [ComposeBaseTheme] with correct colors, adaptive typography, and spacing.
 * - Background matches runtime via [AppBrandedSurface] (surface_subtle + Figma ellipses).
 * - Theme mode (light vs dark) matches the preview configuration.
 *
 * @param modifier Optional modifier applied to the root branded surface.
 * @param darkTheme Whether to render in dark theme (defaults to system / preview configuration).
 * @param content The composable content to render inside the preview.
 */
@Composable
fun AppBasePreview(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    ComposeBaseTheme(darkTheme = darkTheme) {
        AppBrandedSurface(modifier = modifier) {
            content()
        }
    }
}
