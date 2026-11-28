package com.pgdiscovery.marketplace

import android.app.Application
import android.os.Build
import android.os.Looper
import com.pgdiscovery.marketplace.core.logging.AppLifecycleLogger
import com.pgdiscovery.marketplace.core.logging.AppLogger
import com.pgdiscovery.marketplace.core.logging.CrashlyticsTree
import com.pgdiscovery.marketplace.core.logging.FileLoggingTree
import com.pgdiscovery.marketplace.core.logging.LogFileManager
import com.pgdiscovery.marketplace.core.logging.LogSession
import com.pgdiscovery.marketplace.core.rbac.UserSessionManager
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class PGDiscoveryMarketplaceApp : Application() {

    @Inject
    lateinit var logFileManager: LogFileManager

    @Inject
    lateinit var fileLoggingTree: FileLoggingTree

    @Inject
    lateinit var crashlyticsTree: CrashlyticsTree

    @Inject
    lateinit var logSession: LogSession

    @Inject
    lateinit var appLifecycleLogger: AppLifecycleLogger

    @Inject
    lateinit var userSessionManager: UserSessionManager

    override fun onCreate() {
        super.onCreate()
        disableFirebaseRemoteCollectionForPlaceholderConfig()
        SharedPrefsManager.init(this)
        userSessionManager.restoreFromPrefs()

        Timber.plant(fileLoggingTree)
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(crashlyticsTree)
        }

        val userId = userSessionManager.current?.id?.takeIf { it.isNotBlank() }
        logFileManager.writeSessionHeader(
            appVersion = BuildConfig.VERSION_NAME,
            flavor = BuildConfig.FLAVOR,
            buildType = BuildConfig.BUILD_TYPE,
            deviceModel = listOf(Build.MANUFACTURER, Build.MODEL)
                .joinToString(" ")
                .trim()
                .ifBlank { "Android" },
            sdkInt = Build.VERSION.SDK_INT,
            userId = userId,
        )

        if (!userId.isNullOrBlank()) {
            runCatching {
                FirebaseCrashlytics.getInstance().apply {
                    setUserId(userId)
                    setCustomKey("sessionId", logSession.sessionId)
                    setCustomKey("flavor", BuildConfig.FLAVOR)
                }
            }
        } else {
            runCatching {
                FirebaseCrashlytics.getInstance().setCustomKey("sessionId", logSession.sessionId)
            }
        }

        installUncaughtExceptionHandler()
        appLifecycleLogger.start()
        AppLogger.life("Application onCreate complete sess=${logSession.sessionId}")
    }

    /**
     * google-services.json currently ships placeholder Firebase credentials.
     * Firebase Performance / Installations crash the process on a background
     * thread when the API key is missing or not in Google's expected format.
     * Keep remote collection off until a real Firebase project is wired.
     */
    private fun disableFirebaseRemoteCollectionForPlaceholderConfig() {
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
        runCatching {
            FirebasePerformance.getInstance().isPerformanceCollectionEnabled = false
        }.onFailure { Timber.w(it, "Unable to disable Firebase Performance") }
        runCatching {
            FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = false
        }.onFailure { Timber.w(it, "Unable to disable Firebase Crashlytics") }
        runCatching {
            FirebaseAnalytics.getInstance(this).setAnalyticsCollectionEnabled(false)
        }.onFailure { Timber.w(it, "Unable to disable Firebase Analytics") }
    }

    private fun installUncaughtExceptionHandler() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                AppLogger.err(
                    "Uncaught exception on ${thread.name}",
                    throwable,
                )
                logFileManager.flush()
            }
            // Placeholder Firebase keys can throw on Perf/Installations worker threads.
            // Swallow those so local/dev runs stay usable until real keys are provided.
            if (isNonFatalFirebasePlaceholderFailure(thread, throwable)) {
                Timber.w(throwable, "Ignored non-fatal Firebase placeholder failure on ${thread.name}")
            } else {
                previous?.uncaughtException(thread, throwable)
            }
        }
    }

    private fun isNonFatalFirebasePlaceholderFailure(
        thread: Thread,
        throwable: Throwable,
    ): Boolean {
        if (thread === Looper.getMainLooper().thread) return false
        val message = throwable.message.orEmpty()
        return throwable is IllegalArgumentException &&
            message.contains("Firebase API key", ignoreCase = true)
    }
}
