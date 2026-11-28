package com.pgdiscovery.marketplace.core.logging

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.pgdiscovery.marketplace.core.rbac.RbacSessionCoordinator
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Records process foreground / background transitions for the diagnostic trail,
 * and refreshes RBAC permissions on each foreground resume.
 */
@Singleton
class AppLifecycleLogger @Inject constructor(
    private val logFileManager: LogFileManager,
    private val rbacSessionCoordinator: RbacSessionCoordinator,
) : DefaultLifecycleObserver {

    private var hasEnteredBackground = false

    fun start() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        AppLogger.life("ProcessLifecycle observer registered")
    }

    override fun onStart(owner: LifecycleOwner) {
        AppLogger.life("App foreground")
        if (hasEnteredBackground) {
            rbacSessionCoordinator.refreshPermissionsOnResume()
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        hasEnteredBackground = true
        AppLogger.life("App background")
        logFileManager.flush()
    }
}
