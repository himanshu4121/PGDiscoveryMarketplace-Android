package com.pgdiscovery.marketplace.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Central sealed catalog of Navigation 3 keys (routes + arguments).
 *
 * - No-arg destinations: [data object]
 * - Destinations with args: [data class]
 *
 * Process death / config restore is handled by [rememberNavBackStack] via `@Serializable`.
 * Do not add custom [Saver]s or string route maps for keys.
 *
 * Owner scope (v1): authenticated PG Owner main graph only.
 * Future roles (seeker / admin) can add parallel tab key hierarchies without changing Owner keys.
 */
@Serializable
sealed interface AppNavKey : NavKey

/** Top-level bottom-navigation destinations hosted by the authenticated Owner Main Graph. */
@Serializable
sealed interface MainTabNavKey : AppNavKey

@Serializable
data object DashboardTabNavKey : MainTabNavKey {
    const val ID = "dashboard"
}

@Serializable
data object PropertiesTabNavKey : MainTabNavKey {
    const val ID = "properties"
}

@Serializable
data object LeadsTabNavKey : MainTabNavKey {
    const val ID = "leads"
}

@Serializable
data object VisitsTabNavKey : MainTabNavKey {
    const val ID = "visits"
}

@Serializable
data object AnalyticsTabNavKey : MainTabNavKey {
    const val ID = "analytics"
}

/** Secondary Owner destinations (not in the primary 5-tab bottom bar). */
@Serializable
data object SubscriptionNavKey : AppNavKey

@Serializable
data object ProfileNavKey : AppNavKey

/** Unauthenticated auth graph destinations (static / no-API). */
@Serializable
data object LoginNavKey : AppNavKey

@Serializable
data object OwnerSignupNavKey : AppNavKey

fun MainTabNavKey.tabId(): String = when (this) {
    DashboardTabNavKey -> DashboardTabNavKey.ID
    PropertiesTabNavKey -> PropertiesTabNavKey.ID
    LeadsTabNavKey -> LeadsTabNavKey.ID
    VisitsTabNavKey -> VisitsTabNavKey.ID
    AnalyticsTabNavKey -> AnalyticsTabNavKey.ID
}
