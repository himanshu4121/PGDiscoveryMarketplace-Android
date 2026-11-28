package com.pgdiscovery.marketplace.core.permission

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * UI-facing API for requesting any [AppPermission].
 *
 * Provided by [AppPermissionHost] through [LocalPermissionController].
 * Future screens request camera, location, etc. the same way:
 *
 * ```
 * val permissions = LocalPermissionController.current
 * permissions.request(AppPermission.Camera) { status ->
 *     if (status.isEffectivelyGranted) { /* continue */ }
 * }
 * ```
 */
interface PermissionController {
    fun status(permission: AppPermission): PermissionStatus

    fun request(
        permission: AppPermission,
        onResult: (PermissionStatus) -> Unit = {},
    )

    fun requestOnStartup(
        permission: AppPermission,
        onResult: (PermissionStatus) -> Unit = {},
    )
}

val LocalPermissionController = staticCompositionLocalOf<PermissionController> {
    error("PermissionController is not provided. Wrap the UI in AppPermissionHost.")
}

@Composable
fun rememberAppPermissionHandler(): AppPermissionHandler {
    val context = LocalContext.current.applicationContext
    return remember(context) { AppPermissionHandler(context) }
}
