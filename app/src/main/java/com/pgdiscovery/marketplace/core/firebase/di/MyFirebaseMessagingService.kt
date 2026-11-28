package com.pgdiscovery.marketplace.core.firebase.di

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.pgdiscovery.marketplace.MainActivity
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.common.utils.Constants
import com.pgdiscovery.marketplace.core.firebase.FcmTokenSyncEntryPoint
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.EntryPointAccessors
import kotlin.random.Random

/**
 * FCM entry point: persists token, registers via notifications FCM API when logged in,
 * and shows system notifications for incoming pushes.
 */
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Use onRegistered when FID-based FCM registration is enabled",
        replaceWith = ReplaceWith("onRegistered(installationId)"),
    )
    override fun onNewToken(token: String) {
        if (token.isBlank()) return
        SharedPrefsManager.setStr(Constants.DEVICE_TOKEN, token)
        // Dedicated API only — never Home dashboard.
        if (SharedPrefsManager.getBool(Constants.IS_LOGGED_IN)) {
            runCatching {
                EntryPointAccessors.fromApplication(
                    applicationContext,
                    FcmTokenSyncEntryPoint::class.java,
                ).fcmTokenSyncManager().registerCurrentTokenAsync()
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val title = message.notification?.title
            ?: data[DATA_TITLE].orEmpty()
        val body = message.notification?.body
            ?: data[DATA_BODY].orEmpty()

        if (title.isBlank() && body.isBlank()) return

        showNotification(
            title = title.ifBlank { getString(R.string.app_name) },
            body = body,
            data = data,
        )
    }

    private fun showNotification(
        title: String,
        body: String,
        data: Map<String, String>,
    ) {
        val notificationManager = getSystemService(NotificationManager::class.java) ?: return
        ensureDefaultChannel(notificationManager)

        val notification = notificationBuilder(
            title = title,
            body = body,
            contentIntent = createContentIntent(data),
        ).build()

        notificationManager.notify(Random.nextInt(), notification)
    }

    private fun notificationBuilder(
        title: String,
        body: String,
        contentIntent: PendingIntent,
    ): NotificationCompat.Builder =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_home_bell)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentIntent)

    private fun createContentIntent(data: Map<String, String>): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            data[Constants.NOTIFICATION_TYPE]?.let { putExtra(Constants.NOTIFICATION_TYPE, it) }
            data[Constants.NOTIFICATION_DATA]?.let { putExtra(Constants.NOTIFICATION_DATA, it) }
            // Flat FCM data keys used by the notification center deep-link mapper.
            data["type"]?.let { putExtra(Constants.NOTIFICATION_TYPE, it) }
            data.forEach { (key, value) ->
                if (key != DATA_TITLE && key != DATA_BODY) {
                    putExtra(key, value)
                }
            }
        }
        return PendingIntent.getActivity(
            this,
            Random.nextInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureDefaultChannel(notificationManager: NotificationManager) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_general_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = getString(R.string.notification_channel_general_description)
        }
        notificationManager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "pg_discovery_marketplace_general"
        private const val DATA_TITLE = "title"
        private const val DATA_BODY = "body"
    }
}
