package com.pgdiscovery.marketplace.core.permission

import android.Manifest
import android.os.Build
import androidx.annotation.StringRes
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.common.utils.Constants

/**
 * Catalog of runtime permissions the app can request.
 *
 * Add a new `data object` here when a future feature needs another permission.
 * [PermissionHandler] and [AppPermissionHost] then handle check / rationale /
 * system prompt / settings without a per-feature permission stack.
 */
sealed class AppPermission {
    abstract val id: String
    abstract val manifestPermissions: List<String>
    abstract val minSdk: Int
    @get:StringRes abstract val titleRes: Int
    @get:StringRes abstract val messageRes: Int
    @get:StringRes abstract val settingsMessageRes: Int
    abstract val requestedPrefKey: String

    /**
     * When true, an in-app rationale is shown before the system dialog
     * (required for notification permission on Google Play).
     */
    open val requiresInAppRationale: Boolean = false

    /** When true, [AppPermissionHost] asks after splash on first launch. */
    open val requestOnStartup: Boolean = false

    fun runtimeManifestPermissions(sdkInt: Int = Build.VERSION.SDK_INT): List<String> {
        if (sdkInt < minSdk) return emptyList()
        return manifestPermissions
    }

    @Suppress("InlinedApi")
    data object Notifications : AppPermission() {
        override val id: String = "notifications"
        override val manifestPermissions: List<String> =
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        override val minSdk: Int = Build.VERSION_CODES.TIRAMISU
        override val titleRes: Int = R.string.permission_notifications_title
        override val messageRes: Int = R.string.permission_notifications_message
        override val settingsMessageRes: Int = R.string.permission_notifications_settings_message
        override val requestedPrefKey: String = Constants.PERMISSION_NOTIFICATIONS_PROMPTED
        override val requiresInAppRationale: Boolean = true
        override val requestOnStartup: Boolean = true
    }

    data object Camera : AppPermission() {
        override val id: String = "camera"
        override val manifestPermissions: List<String> = listOf(Manifest.permission.CAMERA)
        override val minSdk: Int = Build.VERSION_CODES.M
        override val titleRes: Int = R.string.permission_camera_title
        override val messageRes: Int = R.string.permission_camera_message
        override val settingsMessageRes: Int = R.string.permission_camera_settings_message
        override val requestedPrefKey: String = Constants.PERMISSION_CAMERA_PROMPTED
    }

    companion object {
        val all: List<AppPermission> = listOf(Notifications, Camera)
        val startup: List<AppPermission> = all.filter { it.requestOnStartup }
    }
}

enum class PermissionStatus {
    Granted,
    Denied,
    PermanentlyDenied,
    NotRequired,
}

val PermissionStatus.isEffectivelyGranted: Boolean
    get() = this == PermissionStatus.Granted || this == PermissionStatus.NotRequired
