package com.pgdiscovery.marketplace.core.navigation

import androidx.navigation3.runtime.NavKey

/**
 * Human-readable screen labels for diagnostic logs.
 */
fun NavKey?.toLogScreenName(): String {
    val key = this ?: return "Unknown Screen"
    return when (key) {
        is DashboardTabNavKey -> "Owner Dashboard"
        is PropertiesTabNavKey -> "Owner Properties"
        is LeadsTabNavKey -> "Owner Leads"
        is VisitsTabNavKey -> "Owner Visits"
        is AnalyticsTabNavKey -> "Owner Analytics"
        is SubscriptionNavKey -> "Owner Subscription"
        is ProfileNavKey -> "Owner Profile"
        is LoginNavKey -> "Login Screen"
        is OwnerSignupNavKey -> "Owner Signup Screen"
        else -> "Unknown Screen"
    }
}

/** Optional id suffix for logs (safe ids only — no PII names). */
fun NavKey?.toLogScreenDetail(): String? = when (this) {
    is MainTabNavKey -> tabId()
    else -> null
}
