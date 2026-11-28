package com.pgdiscovery.marketplace.core.rbac

import com.pgdiscovery.marketplace.core.common.utils.Constants
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hydrates / refreshes RBAC session for the foundation shell.
 * Auth API wiring lands with the login feature — until then, cold start restores prefs only.
 */
@Singleton
class RbacSessionCoordinator @Inject constructor(
    private val userSessionManager: UserSessionManager,
) {
    private val mutex = Mutex()

    /**
     * @return true if the stored session is still valid;
     * false if the user must be sent to login.
     */
    suspend fun hydrateOnColdStart(): Boolean = mutex.withLock {
        if (!SharedPrefsManager.getBool(Constants.IS_LOGGED_IN)) {
            userSessionManager.clear()
            return false
        }
        val token = SharedPrefsManager.getStr(Constants.AUTH_TOKEN)
        if (token.isNullOrBlank()) {
            clearLoggedOut()
            return false
        }
        userSessionManager.restoreFromPrefs()
        return userSessionManager.current != null
    }

    fun refreshPermissionsOnResume() {
        Timber.d("RBAC resume refresh skipped — auth API not wired yet")
    }

    fun clearLoggedOut() {
        userSessionManager.clear()
        SharedPrefsManager.clearAll()
        SharedPrefsManager.setBool(Constants.IS_LOGGED_IN, false)
    }
}
