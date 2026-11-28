package com.pgdiscovery.marketplace.core.permission

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager

/**
 * Base handler for every [AppPermission].
 *
 * Feature code should not call `checkSelfPermission` / settings intents directly.
 * Extend this class only when a permission needs custom status logic
 * (for example combining multiple related manifest keys).
 */
abstract class PermissionHandler {

    protected abstract fun appContext(): Context

    open fun isRuntimeRequired(
        permission: AppPermission,
        sdkInt: Int = Build.VERSION.SDK_INT,
    ): Boolean = sdkInt >= permission.minSdk

    open fun status(
        permission: AppPermission,
        activity: Activity? = null,
    ): PermissionStatus {
        if (!isRuntimeRequired(permission)) return PermissionStatus.NotRequired

        val granted = permission.manifestPermissions.all { key ->
            ContextCompat.checkSelfPermission(appContext(), key) ==
                PackageManager.PERMISSION_GRANTED
        }
        if (granted) return PermissionStatus.Granted

        if (activity != null && shouldShowRationale(activity, permission)) {
            return PermissionStatus.Denied
        }
        if (!hasBeenPrompted(permission)) return PermissionStatus.Denied
        if (activity == null) return PermissionStatus.Denied
        return PermissionStatus.PermanentlyDenied
    }

    open fun shouldShowRationale(
        activity: Activity,
        permission: AppPermission,
    ): Boolean {
        if (!isRuntimeRequired(permission)) return false
        return permission.runtimeManifestPermissions().any { key ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, key)
        }
    }

    open fun hasBeenPrompted(permission: AppPermission): Boolean =
        SharedPrefsManager.getBool(permission.requestedPrefKey, false)

    open fun markPrompted(permission: AppPermission) {
        SharedPrefsManager.setBool(permission.requestedPrefKey, true)
    }

    /**
     * Startup prompts run once per permission, never block the app, and
     * skip when already granted or previously asked.
     */
    open fun shouldRequestOnStartup(
        permission: AppPermission,
        activity: Activity? = null,
    ): Boolean {
        if (!permission.requestOnStartup) return false
        if (!isRuntimeRequired(permission)) return false
        if (status(permission, activity).isEffectivelyGranted) return false
        return !hasBeenPrompted(permission)
    }

    open fun openAppSettings(activity: Activity? = null) {
        val context = activity ?: appContext()
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            if (activity == null) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(intent)
    }
}

/**
 * Default app-wide implementation. Use [rememberAppPermissionHandler] from Compose.
 */
class AppPermissionHandler(
    private val context: Context,
) : PermissionHandler() {
    override fun appContext(): Context = context.applicationContext
}
