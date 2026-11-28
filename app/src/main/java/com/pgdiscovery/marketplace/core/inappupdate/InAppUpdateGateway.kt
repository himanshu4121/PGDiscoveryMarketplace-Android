package com.pgdiscovery.marketplace.core.inappupdate

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.install.InstallStateUpdatedListener

/**
 * Thin wrapper around Play's [com.google.android.play.core.appupdate.AppUpdateManager]
 * so update orchestration stays testable and isolated from UI.
 */
interface InAppUpdateGateway {
    suspend fun getAppUpdateInfo(): AppUpdateInfo

    fun startUpdateFlow(
        appUpdateInfo: AppUpdateInfo,
        activityResultLauncher: ActivityResultLauncher<IntentSenderRequest>,
        type: InAppUpdateType,
    ): Boolean

    suspend fun completeUpdate()

    fun registerListener(listener: InstallStateUpdatedListener)

    fun unregisterListener(listener: InstallStateUpdatedListener)
}
