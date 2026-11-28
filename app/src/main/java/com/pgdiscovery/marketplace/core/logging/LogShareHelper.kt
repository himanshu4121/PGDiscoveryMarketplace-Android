package com.pgdiscovery.marketplace.core.logging

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.pgdiscovery.marketplace.R
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Zips log files and opens the system share sheet via FileProvider.
 */
@Singleton
class LogShareHelper @Inject constructor(
    private val logFileManager: LogFileManager,
) {

    fun shareLogs(context: Context): Boolean {
        val zip = logFileManager.createShareZip()
        if (zip == null) {
            Toast.makeText(
                context,
                context.getString(R.string.user_settings_logs_empty),
                Toast.LENGTH_SHORT,
            ).show()
            return false
        }
        return shareFile(context, zip, "application/zip", zip.name)
    }

    private fun shareFile(
        context: Context,
        file: File,
        mimeType: String,
        fileName: String,
    ): Boolean {
        return try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val send = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(
                send,
                context.getString(R.string.user_settings_share_logs_chooser),
            ).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            Toast.makeText(
                context,
                context.getString(R.string.user_settings_share_logs_failed),
                Toast.LENGTH_SHORT,
            ).show()
            false
        }
    }
}
