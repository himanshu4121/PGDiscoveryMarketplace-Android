package com.pgdiscovery.marketplace.core.logging

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Forwards INFO+ messages as Crashlytics breadcrumbs and ERROR as non-fatals.
 */
@Singleton
class CrashlyticsTree @Inject constructor(
    private val sanitizer: LogSanitizer,
) : Timber.Tree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority < Log.INFO) return
        val crashlytics = runCatching { FirebaseCrashlytics.getInstance() }.getOrNull() ?: return
        val safeMessage = sanitizer.sanitize(message)
        val label = tag?.takeIf { it.isNotBlank() } ?: "App"
        crashlytics.log("$label: $safeMessage")
        if (priority >= Log.ERROR) {
            val error = t ?: RuntimeException(safeMessage)
            crashlytics.recordException(error)
        }
    }
}
