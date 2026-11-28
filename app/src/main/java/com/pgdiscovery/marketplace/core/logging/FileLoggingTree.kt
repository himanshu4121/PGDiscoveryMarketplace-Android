package com.pgdiscovery.marketplace.core.logging

import android.util.Log
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Timber tree that persists every log line to rolling files via [LogFileManager].
 */
@Singleton
class FileLoggingTree @Inject constructor(
    private val logFileManager: LogFileManager,
) : Timber.Tree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // Skip extremely chatty verbose lines in files; DEBUG+ is enough for diagnostics.
        if (priority < Log.DEBUG) return
        logFileManager.enqueue(priority, tag, message, t)
    }
}
