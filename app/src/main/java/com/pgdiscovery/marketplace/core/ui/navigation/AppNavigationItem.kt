package com.pgdiscovery.marketplace.core.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.navigation.AnalyticsTabNavKey
import com.pgdiscovery.marketplace.core.navigation.DashboardTabNavKey
import com.pgdiscovery.marketplace.core.navigation.LeadsTabNavKey
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.navigation.PropertiesTabNavKey
import com.pgdiscovery.marketplace.core.navigation.VisitsTabNavKey

/**
 * Represents a single destination item in the application's top-level adaptive navigation.
 *
 * Designed to be consumed uniformly by both [AppBottomNavigationBar] (on compact phones)
 * and [AppNavigationRail] (on foldable devices and wide displays) without duplicating
 * screen-level destination definitions.
 */
@Immutable
data class AppNavigationItem(
    val id: String,
    @get:StringRes val labelRes: Int,
    @get:DrawableRes val iconRes: Int,
    val badgeCount: Int? = null,
    val hasBadgeDot: Boolean = false,
    @get:StringRes val contentDescriptionRes: Int? = null,
)

/**
 * PG Owner primary tabs — mirrors the website mobile bottom bar
 * (Dashboard, Properties, Leads, Visits, Analytics).
 * Subscription and Profile remain secondary destinations.
 */
fun mainAppNavigationItems(): List<AppNavigationItem> = listOf(
    AppNavigationItem(
        id = DashboardTabNavKey.ID,
        labelRes = R.string.nav_dashboard,
        iconRes = R.drawable.ic_nav_dashboard,
        contentDescriptionRes = R.string.nav_dashboard_cd,
    ),
    AppNavigationItem(
        id = PropertiesTabNavKey.ID,
        labelRes = R.string.nav_properties,
        iconRes = R.drawable.ic_nav_properties,
        contentDescriptionRes = R.string.nav_properties_cd,
    ),
    AppNavigationItem(
        id = LeadsTabNavKey.ID,
        labelRes = R.string.nav_leads,
        iconRes = R.drawable.ic_nav_leads,
        contentDescriptionRes = R.string.nav_leads_cd,
    ),
    AppNavigationItem(
        id = VisitsTabNavKey.ID,
        labelRes = R.string.nav_visits,
        iconRes = R.drawable.ic_nav_visits,
        contentDescriptionRes = R.string.nav_visits_cd,
    ),
    AppNavigationItem(
        id = AnalyticsTabNavKey.ID,
        labelRes = R.string.nav_analytics,
        iconRes = R.drawable.ic_nav_analytics,
        contentDescriptionRes = R.string.nav_analytics_cd,
    ),
)

fun AppNavigationItem.toMainTabNavKey(): MainTabNavKey = when (id) {
    DashboardTabNavKey.ID -> DashboardTabNavKey
    PropertiesTabNavKey.ID -> PropertiesTabNavKey
    LeadsTabNavKey.ID -> LeadsTabNavKey
    VisitsTabNavKey.ID -> VisitsTabNavKey
    AnalyticsTabNavKey.ID -> AnalyticsTabNavKey
    else -> DashboardTabNavKey
}

@Composable
fun AppNavigationItem.resolvedLabel(): String = stringResource(labelRes)

@Composable
fun AppNavigationItem.resolvedContentDescription(): String =
    contentDescriptionRes?.let { stringResource(it) } ?: resolvedLabel()
