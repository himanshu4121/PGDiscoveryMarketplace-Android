package com.pgdiscovery.marketplace.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.pgdiscovery.marketplace.R

/**
 * Extended semantic color tokens that sit alongside Material 3 [androidx.compose.material3.ColorScheme].
 *
 * UI should prefer:
 * - [MaterialTheme.colorScheme] for primary / secondary / tertiary / surface / error / outline
 * - [MaterialTheme.appColors] for success / warning / info / accent / borders / text helpers
 *
 * Never hardcode hex values in screens or components.
 */
@Immutable
data class AppColors(
    val accent: Color,
    val onAccent: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val borderDefault: Color,
    val borderSubtle: Color,
    val borderStrong: Color,
    val borderFocus: Color,
    val surfaceBase: Color,
    val surfaceSubtle: Color,
    val surfaceElevated: Color,
    val surfaceTinted: Color,
    val surfaceDark: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val textDisabled: Color,
    val statusConfirmed: Color,
    val statusConfirmedContainer: Color,
    val statusPartiallyFulfilled: Color,
    val statusPartiallyFulfilledContainer: Color,
    val statusFulfilled: Color,
    val statusFulfilledContainer: Color,
    val statusCancelled: Color,
    val statusCancelledContainer: Color,
)

val LocalAppColors = staticCompositionLocalOf {
    AppColors(
        accent = Color.Unspecified,
        onAccent = Color.Unspecified,
        success = Color.Unspecified,
        onSuccess = Color.Unspecified,
        successContainer = Color.Unspecified,
        onSuccessContainer = Color.Unspecified,
        warning = Color.Unspecified,
        onWarning = Color.Unspecified,
        warningContainer = Color.Unspecified,
        onWarningContainer = Color.Unspecified,
        info = Color.Unspecified,
        onInfo = Color.Unspecified,
        infoContainer = Color.Unspecified,
        onInfoContainer = Color.Unspecified,
        borderDefault = Color.Unspecified,
        borderSubtle = Color.Unspecified,
        borderStrong = Color.Unspecified,
        borderFocus = Color.Unspecified,
        surfaceBase = Color.Unspecified,
        surfaceSubtle = Color.Unspecified,
        surfaceElevated = Color.Unspecified,
        surfaceTinted = Color.Unspecified,
        surfaceDark = Color.Unspecified,
        textPrimary = Color.Unspecified,
        textSecondary = Color.Unspecified,
        textTertiary = Color.Unspecified,
        textDisabled = Color.Unspecified,
        statusConfirmed = Color.Unspecified,
        statusConfirmedContainer = Color.Unspecified,
        statusPartiallyFulfilled = Color.Unspecified,
        statusPartiallyFulfilledContainer = Color.Unspecified,
        statusFulfilled = Color.Unspecified,
        statusFulfilledContainer = Color.Unspecified,
        statusCancelled = Color.Unspecified,
        statusCancelledContainer = Color.Unspecified,
    )
}

val MaterialTheme.appColors: AppColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppColors.current

@Composable
internal fun lightAppColors(): AppColors = AppColors(
    accent = colorResource(R.color.md_theme_light_accent),
    onAccent = colorResource(R.color.md_theme_light_on_accent),
    success = colorResource(R.color.md_theme_light_success),
    onSuccess = colorResource(R.color.md_theme_light_on_success),
    successContainer = colorResource(R.color.md_theme_light_success_container),
    onSuccessContainer = colorResource(R.color.md_theme_light_on_success_container),
    warning = colorResource(R.color.md_theme_light_warning),
    onWarning = colorResource(R.color.md_theme_light_on_warning),
    warningContainer = colorResource(R.color.md_theme_light_warning_container),
    onWarningContainer = colorResource(R.color.md_theme_light_on_warning_container),
    info = colorResource(R.color.md_theme_light_info),
    onInfo = colorResource(R.color.md_theme_light_on_info),
    infoContainer = colorResource(R.color.md_theme_light_info_container),
    onInfoContainer = colorResource(R.color.md_theme_light_on_info_container),
    borderDefault = colorResource(R.color.md_theme_light_border_default),
    borderSubtle = colorResource(R.color.md_theme_light_border_subtle),
    borderStrong = colorResource(R.color.md_theme_light_border_strong),
    borderFocus = colorResource(R.color.md_theme_light_border_focus),
    surfaceBase = colorResource(R.color.md_theme_light_surface_base),
    surfaceSubtle = colorResource(R.color.md_theme_light_surface_subtle),
    surfaceElevated = colorResource(R.color.md_theme_light_surface_elevated),
    surfaceTinted = colorResource(R.color.md_theme_light_surface_tinted),
    surfaceDark = colorResource(R.color.md_theme_light_surface_dark),
    textPrimary = colorResource(R.color.md_theme_light_text_primary),
    textSecondary = colorResource(R.color.md_theme_light_text_secondary),
    textTertiary = colorResource(R.color.md_theme_light_text_tertiary),
    textDisabled = colorResource(R.color.md_theme_light_text_disabled),
    statusConfirmed = colorResource(R.color.status_confirmed),
    statusConfirmedContainer = colorResource(R.color.status_confirmed_container),
    statusPartiallyFulfilled = colorResource(R.color.status_partially_fulfilled),
    statusPartiallyFulfilledContainer = colorResource(R.color.status_partially_fulfilled_container),
    statusFulfilled = colorResource(R.color.status_fulfilled),
    statusFulfilledContainer = colorResource(R.color.status_fulfilled_container),
    statusCancelled = colorResource(R.color.status_cancelled),
    statusCancelledContainer = colorResource(R.color.status_cancelled_container),
)

@Composable
internal fun darkAppColors(): AppColors = AppColors(
    accent = colorResource(R.color.md_theme_dark_accent),
    onAccent = colorResource(R.color.md_theme_dark_on_accent),
    success = colorResource(R.color.md_theme_dark_success),
    onSuccess = colorResource(R.color.md_theme_dark_on_success),
    successContainer = colorResource(R.color.md_theme_dark_success_container),
    onSuccessContainer = colorResource(R.color.md_theme_dark_on_success_container),
    warning = colorResource(R.color.md_theme_dark_warning),
    onWarning = colorResource(R.color.md_theme_dark_on_warning),
    warningContainer = colorResource(R.color.md_theme_dark_warning_container),
    onWarningContainer = colorResource(R.color.md_theme_dark_on_warning_container),
    info = colorResource(R.color.md_theme_dark_info),
    onInfo = colorResource(R.color.md_theme_dark_on_info),
    infoContainer = colorResource(R.color.md_theme_dark_info_container),
    onInfoContainer = colorResource(R.color.md_theme_dark_on_info_container),
    borderDefault = colorResource(R.color.md_theme_dark_border_default),
    borderSubtle = colorResource(R.color.md_theme_dark_border_subtle),
    borderStrong = colorResource(R.color.md_theme_dark_border_strong),
    borderFocus = colorResource(R.color.md_theme_dark_border_focus),
    surfaceBase = colorResource(R.color.md_theme_dark_surface_base),
    surfaceSubtle = colorResource(R.color.md_theme_dark_surface_subtle),
    surfaceElevated = colorResource(R.color.md_theme_dark_surface_elevated),
    surfaceTinted = colorResource(R.color.md_theme_dark_surface_tinted),
    surfaceDark = colorResource(R.color.md_theme_dark_surface_dark),
    textPrimary = colorResource(R.color.md_theme_dark_text_primary),
    textSecondary = colorResource(R.color.md_theme_dark_text_secondary),
    textTertiary = colorResource(R.color.md_theme_dark_text_tertiary),
    textDisabled = colorResource(R.color.md_theme_dark_text_disabled),
    statusConfirmed = colorResource(R.color.status_confirmed),
    statusConfirmedContainer = colorResource(R.color.md_theme_dark_info_container),
    statusPartiallyFulfilled = colorResource(R.color.status_partially_fulfilled),
    statusPartiallyFulfilledContainer = colorResource(R.color.md_theme_dark_warning_container),
    statusFulfilled = colorResource(R.color.status_fulfilled),
    statusFulfilledContainer = colorResource(R.color.md_theme_dark_success_container),
    statusCancelled = colorResource(R.color.status_cancelled),
    statusCancelledContainer = colorResource(R.color.md_theme_dark_error_container),
)
