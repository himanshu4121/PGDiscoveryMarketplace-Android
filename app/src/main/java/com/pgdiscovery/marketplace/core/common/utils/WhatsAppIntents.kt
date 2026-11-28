package com.pgdiscovery.marketplace.core.common.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

/**
 * Shared WhatsApp helpers for contact chat and install redirects.
 * When WhatsApp is not installed, opens the official download page instead of a toast.
 */
object WhatsAppIntents {

    private const val DOWNLOAD_URL = "https://www.whatsapp.com/download"
    private val WHATSAPP_PACKAGES = listOf("com.whatsapp", "com.whatsapp.w4b")

    fun isInstalled(context: Context): Boolean =
        WHATSAPP_PACKAGES.any { packageName -> isPackageInstalled(context, packageName) }

    /**
     * Opens a WhatsApp chat for [phone]. Digits-only; 10-digit Indian numbers get a `91` prefix.
     * Returns `false` when [phone] has no usable digits.
     * If the chat intent cannot start (or WhatsApp is missing), opens the WhatsApp download page.
     */
    fun openChat(context: Context, phone: String?): Boolean {
        val digits = phone?.filter { it.isDigit() }.orEmpty()
        val cleanPhone = if (digits.length == 10) "91$digits" else digits
        if (cleanPhone.isEmpty()) return false
        if (!isInstalled(context)) {
            openDownloadPage(context)
            return true
        }
        return try {
            context.startActivity(viewIntent(context, "https://wa.me/$cleanPhone"))
            true
        } catch (_: Exception) {
            openDownloadPage(context)
            true
        }
    }

    fun openDownloadPage(context: Context) {
        try {
            context.startActivity(viewIntent(context, DOWNLOAD_URL))
        } catch (_: Exception) {
            // No browser / activity available — nothing else to do.
        }
    }

    private fun viewIntent(context: Context, url: String): Intent {
        return Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}
