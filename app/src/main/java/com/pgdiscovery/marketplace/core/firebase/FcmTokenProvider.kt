package com.pgdiscovery.marketplace.core.firebase

import com.pgdiscovery.marketplace.core.common.utils.Constants
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
import com.google.android.gms.tasks.Task
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Resolves the device FCM registration token for
 * `POST /api/v1/notifications/fcm-token` via [FcmTokenSyncManager].
 *
 * Prefers the value persisted from [com.pgdiscovery.marketplace.core.firebase.di.MyFirebaseMessagingService.onNewToken];
 * falls back to a live Firebase fetch when prefs are empty.
 */
object FcmTokenProvider {

    suspend fun resolveToken(): String? {
        val cached = SharedPrefsManager.getStr(Constants.DEVICE_TOKEN)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
        if (cached != null) return cached

        return try {
            val token = FirebaseMessaging.getInstance().token.awaitResult()
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
            if (token != null) {
                SharedPrefsManager.setStr(Constants.DEVICE_TOKEN, token)
            }
            token
        } catch (t: Throwable) {
            Timber.w(t, "Unable to resolve FCM token")
            null
        }
    }
}

private suspend fun <T> Task<T>.awaitResult(): T =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { result ->
            if (continuation.isActive) continuation.resume(result)
        }
        addOnFailureListener { error ->
            if (continuation.isActive) continuation.resumeWithException(error)
        }
        addOnCanceledListener {
            continuation.cancel()
        }
    }
