package com.pgdiscovery.marketplace.core.firebase

import com.pgdiscovery.marketplace.core.common.utils.Constants
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves and persists this device's FCM token locally.
 * Backend sync via notifications API is deferred until that feature is wired.
 */
@Singleton
class FcmTokenSyncManager @Inject constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    /** Fire-and-forget register when logged in (login success, onNewToken). */
    fun registerCurrentTokenAsync() {
        scope.launch {
            runCatching { registerCurrentToken() }
                .onFailure { Timber.w(it, "FCM register failed") }
        }
    }

    /**
     * Resolves token (prefs or Firebase) and persists DEVICE_TOKEN locally.
     * Backend registration is deferred until the notifications feature is wired.
     */
    suspend fun registerCurrentToken() = mutex.withLock {
        if (!SharedPrefsManager.getBool(Constants.IS_LOGGED_IN)) {
            Timber.d("FCM register skipped — not logged in")
            return
        }
        if (SharedPrefsManager.getStr(Constants.AUTH_TOKEN).isNullOrBlank()) {
            Timber.d("FCM register skipped — no access token")
            return
        }
        val token = FcmTokenProvider.resolveToken()?.trim()?.takeIf { it.isNotEmpty() }
        if (token == null) {
            Timber.w("FCM register skipped — token unavailable")
            return
        }
        SharedPrefsManager.setStr(Constants.DEVICE_TOKEN, token)
        Timber.d("FCM token persisted locally — backend sync deferred")
    }

    /**
     * Clears local DEVICE_TOKEN.
     * Call **before** session/prefs wipe on logout.
     */
    suspend fun unregisterCurrentToken() = mutex.withLock {
        SharedPrefsManager.setStr(Constants.DEVICE_TOKEN, "")
        Timber.d("FCM token cleared locally — backend sync deferred")
    }

    fun unregisterCurrentTokenAsync(onFinished: (() -> Unit)? = null) {
        scope.launch {
            runCatching { unregisterCurrentToken() }
            onFinished?.invoke()
        }
    }
}
