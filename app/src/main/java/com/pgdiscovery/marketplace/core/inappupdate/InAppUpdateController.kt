package com.pgdiscovery.marketplace.core.inappupdate

import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.pgdiscovery.marketplace.core.common.di.IoDispatcher
import com.pgdiscovery.marketplace.core.common.di.MainDispatcher
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.ActivityResult.RESULT_IN_APP_UPDATE_FAILED
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-scoped coordinator for Google Play in-app updates.
 *
 * Uses only the official Play In-App Updates API system UI:
 * - Immediate: full-screen Play flow (consent, download, install)
 * - Flexible: Play consent dialog, then [completeUpdate] which shows Play's
 *   native restart/install screen when the download finishes
 *
 * No custom banners, dialogs, or snackbars are shown by the app.
 */
@Singleton
class InAppUpdateController @Inject constructor(
    private val gateway: InAppUpdateGateway,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
) {
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val checkMutex = Mutex()

    private val phase = AtomicReference(InAppUpdatePhase.Idle)
    private val listenerRegistered = AtomicBoolean(false)
    private val isLaunchingFlow = AtomicBoolean(false)
    private val flexibleConsentConsumedThisProcess = AtomicBoolean(false)
    private val isCompletingFlexibleUpdate = AtomicBoolean(false)

    @Volatile
    private var lastRequestedType: InAppUpdateType? = null

    private val installListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.PENDING,
            InstallStatus.DOWNLOADING,
            -> {
                phase.set(InAppUpdatePhase.Downloading)
            }
            InstallStatus.DOWNLOADED -> {
                completeFlexibleUpdateWithPlayUi()
            }
            InstallStatus.INSTALLING -> {
                phase.set(InAppUpdatePhase.Installing)
            }
            InstallStatus.INSTALLED -> {
                phase.set(InAppUpdatePhase.Idle)
                lastRequestedType = null
                isCompletingFlexibleUpdate.set(false)
            }
            InstallStatus.FAILED -> {
                Timber.w("In-app update install failed")
                phase.set(InAppUpdatePhase.Failed)
                isCompletingFlexibleUpdate.set(false)
            }
            InstallStatus.CANCELED -> {
                Timber.i("In-app update install cancelled")
                phase.set(InAppUpdatePhase.Cancelled)
                isCompletingFlexibleUpdate.set(false)
            }
            else -> Unit
        }
    }

    init {
        registerInstallListener()
    }

    /**
     * Checks Play when the host reaches the foreground: starts a new flow if needed,
     * resumes a stalled Immediate update, and completes a Flexible download via Play UI.
     */
    fun onHostResumed(activityResultLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        registerInstallListener()
        scope.launch {
            checkMutex.withLock {
                runCatching { gateway.getAppUpdateInfo() }
                    .onSuccess { info -> handleAppUpdateInfo(info, activityResultLauncher) }
                    .onFailure { error ->
                        Timber.w(error, "Failed to check Google Play for an in-app update")
                    }
            }
        }
    }

    fun onUpdateFlowResult(resultCode: Int) {
        isLaunchingFlow.set(false)
        when (resultCode) {
            Activity.RESULT_OK -> {
                Timber.d("In-app update flow accepted (type=%s)", lastRequestedType)
                if (lastRequestedType == InAppUpdateType.Flexible) {
                    flexibleConsentConsumedThisProcess.set(true)
                }
            }
            Activity.RESULT_CANCELED -> {
                Timber.i("User cancelled the in-app update flow (type=%s)", lastRequestedType)
                if (lastRequestedType == InAppUpdateType.Flexible) {
                    flexibleConsentConsumedThisProcess.set(true)
                }
                phase.set(InAppUpdatePhase.Cancelled)
            }
            RESULT_IN_APP_UPDATE_FAILED -> {
                Timber.w("In-app update flow failed (type=%s)", lastRequestedType)
                phase.set(InAppUpdatePhase.Failed)
            }
            else -> {
                Timber.w("Unexpected in-app update result code: %s", resultCode)
            }
        }
    }

    private suspend fun handleAppUpdateInfo(
        info: AppUpdateInfo,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
    ) {
        Timber.d(
            "Play update info: availability=%s installStatus=%s priority=%s " +
                "availableVersionCode=%s stalenessDays=%s immediateAllowed=%s flexibleAllowed=%s",
            info.updateAvailability(),
            info.installStatus(),
            info.updatePriority(),
            info.availableVersionCode(),
            info.clientVersionStalenessDays(),
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
        )

        when {
            info.installStatus() == InstallStatus.DOWNLOADED -> {
                completeFlexibleUpdateWithPlayUi()
            }
            info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                startUpdate(info, launcher, InAppUpdateType.Immediate, force = true)
            }
            info.installStatus() == InstallStatus.DOWNLOADING ||
                info.installStatus() == InstallStatus.PENDING -> {
                phase.set(InAppUpdatePhase.Downloading)
            }
            info.installStatus() == InstallStatus.INSTALLING -> {
                phase.set(InAppUpdatePhase.Installing)
            }
            info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE -> {
                val type = selectPlayUpdateType(
                    updatePriority = info.updatePriority(),
                    isImmediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
                    isFlexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
                ) ?: return
                if (type == InAppUpdateType.Flexible && flexibleConsentConsumedThisProcess.get()) {
                    Timber.d("Skipping flexible update; user already responded this process")
                    return
                }
                startUpdate(info, launcher, type)
            }
            else -> Unit
        }
    }

    private suspend fun startUpdate(
        info: AppUpdateInfo,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        type: InAppUpdateType,
        force: Boolean = false,
    ) {
        val currentPhase = phase.get()
        if (currentPhase == InAppUpdatePhase.Downloading ||
            currentPhase == InAppUpdatePhase.Installing
        ) {
            Timber.d("Skipping start; update already in progress (%s)", currentPhase)
            return
        }
        if (force) {
            isLaunchingFlow.set(true)
        } else if (!isLaunchingFlow.compareAndSet(false, true)) {
            Timber.d("Skipping start; Play update UI is already launching")
            return
        }

        lastRequestedType = type

        val started = runCatching {
            withContext(mainDispatcher) {
                gateway.startUpdateFlow(info, launcher, type)
            }
        }.onFailure { error ->
            Timber.e(error, "Failed to start %s in-app update flow", type)
        }.getOrDefault(false)

        if (!started) {
            isLaunchingFlow.set(false)
            Timber.w("Play did not start the %s in-app update flow", type)
        }
    }

    /**
     * Triggers Play's native full-screen UI to install a downloaded flexible update.
     * See: AppUpdateManager.completeUpdate()
     */
    private fun completeFlexibleUpdateWithPlayUi() {
        phase.set(InAppUpdatePhase.Downloaded)
        if (!isCompletingFlexibleUpdate.compareAndSet(false, true)) {
            Timber.d("Skipping completeUpdate; Play install UI already requested")
            return
        }
        phase.set(InAppUpdatePhase.Installing)
        scope.launch {
            runCatching {
                withContext(mainDispatcher) {
                    gateway.completeUpdate()
                }
            }.onFailure { error ->
                Timber.e(error, "Failed to complete the downloaded flexible update")
                phase.set(InAppUpdatePhase.Failed)
                isCompletingFlexibleUpdate.set(false)
            }
        }
    }

    private fun registerInstallListener() {
        if (listenerRegistered.compareAndSet(false, true)) {
            gateway.registerListener(installListener)
        }
    }
}
