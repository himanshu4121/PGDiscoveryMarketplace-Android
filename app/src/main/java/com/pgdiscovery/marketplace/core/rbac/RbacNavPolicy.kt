package com.pgdiscovery.marketplace.core.rbac

import com.pgdiscovery.marketplace.core.navigation.AnalyticsTabNavKey
import com.pgdiscovery.marketplace.core.navigation.DashboardTabNavKey
import com.pgdiscovery.marketplace.core.navigation.LeadsTabNavKey
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.navigation.ProfileNavKey
import com.pgdiscovery.marketplace.core.navigation.PropertiesTabNavKey
import com.pgdiscovery.marketplace.core.navigation.SubscriptionNavKey
import com.pgdiscovery.marketplace.core.navigation.VisitsTabNavKey
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems

/**
 * Maps Owner top-level tabs to required view permissions.
 *
 * Until auth is wired, all Owner primary tabs remain visible so the shell is runnable.
 * Future seeker/admin graphs can use parallel policies without changing this Owner map.
 */
object RbacNavPolicy {

    fun filterBottomNavItems(session: UserSession?): List<AppNavigationItem> {
        val items = mainAppNavigationItems()
        // Pre-auth foundation: keep Owner primary tabs visible for shell navigation.
        if (session == null) return items
        return items.filter { item ->
            when (item.id) {
                DashboardTabNavKey.ID,
                PropertiesTabNavKey.ID,
                LeadsTabNavKey.ID,
                VisitsTabNavKey.ID,
                AnalyticsTabNavKey.ID,
                -> true
                else -> false
            }
        }
    }

    fun firstAvailableTabId(session: UserSession?): String? =
        filterBottomNavItems(session).firstOrNull()?.id

    /**
     * Returns true when the authenticated [session] may open [key].
     * Owner primary tabs are allowed in the foundation shell without a session.
     */
    fun canAccessKey(session: UserSession?, key: Any?): Boolean {
        if (key == null) return false
        return when (key) {
            is MainTabNavKey -> true
            is SubscriptionNavKey,
            is ProfileNavKey,
            -> true // allow in foundation shell; tighten once auth lands
            else -> session != null
        }
    }

    /** Convenience for callers that only need a view-level check string for logging/tests. */
    fun requiredViewPermissionForKey(key: Any?): String? = when (key) {
        is DashboardTabNavKey -> PermissionCodes.DASHBOARD_VIEW
        is PropertiesTabNavKey -> PermissionCodes.PROPERTIES_VIEW
        is LeadsTabNavKey -> PermissionCodes.LEADS_VIEW
        is VisitsTabNavKey -> PermissionCodes.VISITS_VIEW
        is AnalyticsTabNavKey -> PermissionCodes.ANALYTICS_VIEW
        is SubscriptionNavKey -> PermissionCodes.SUBSCRIPTION_VIEW
        is ProfileNavKey -> PermissionCodes.PROFILE_VIEW
        else -> null
    }
}
