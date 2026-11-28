package com.pgdiscovery.marketplace.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.pgdiscovery.marketplace.core.logging.AppLogger
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.core.ui.system.DarkSystemBarIcons
import com.pgdiscovery.marketplace.feature.analytics.AnalyticsScreen
import com.pgdiscovery.marketplace.feature.dashboard.DashboardScreen
import com.pgdiscovery.marketplace.feature.leads.LeadsScreen
import com.pgdiscovery.marketplace.feature.profile.ProfileScreen
import com.pgdiscovery.marketplace.feature.properties.PropertiesScreen
import com.pgdiscovery.marketplace.feature.subscription.SubscriptionScreen
import com.pgdiscovery.marketplace.feature.visits.VisitsScreen

/**
 * Authenticated PG Owner Main Graph.
 *
 * Hierarchy:
 * Main Graph → adaptive tabs (Dashboard / Properties / Leads / Visits / Analytics)
 *            → secondary (Subscription / Profile)
 *
 * Seeker/Admin graphs can be added later without changing Owner tab keys.
 */
@Composable
fun AppNavGraph(
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    DarkSystemBarIcons()

    val backStack = rememberNavBackStack(DashboardTabNavKey)
    val navigationItems = mainAppNavigationItems()

    @Suppress("UNUSED_VARIABLE")
    val logoutHandler = onLogout

    LaunchedEffect(backStack.lastOrNull()) {
        val top = backStack.lastOrNull()
        AppLogger.setCurrentScreen(
            screenName = top.toLogScreenName(),
            detail = top.toLogScreenDetail(),
        )
    }

    fun selectTab(tab: MainTabNavKey) {
        val current = backStack.lastOrNull()
        if (current == tab) return
        // Keep a single root tab entry so Back exits the app instead of cycling tabs.
        while (backStack.isNotEmpty()) {
            backStack.removeLastOrNull()
        }
        backStack.add(tab)
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier.fillMaxSize(),
        entryProvider = entryProvider {
            entry<DashboardTabNavKey> {
                DashboardScreen(
                    navigationItems = navigationItems,
                    onTabSelected = ::selectTab,
                    onOpenProfile = {
                        if (backStack.lastOrNull() !is ProfileNavKey) {
                            backStack.add(ProfileNavKey)
                        }
                    },
                )
            }
            entry<PropertiesTabNavKey> {
                PropertiesScreen(
                    navigationItems = navigationItems,
                    onTabSelected = ::selectTab,
                )
            }
            entry<LeadsTabNavKey> {
                LeadsScreen(
                    navigationItems = navigationItems,
                    onTabSelected = ::selectTab,
                )
            }
            entry<VisitsTabNavKey> {
                VisitsScreen(
                    navigationItems = navigationItems,
                    onTabSelected = ::selectTab,
                )
            }
            entry<AnalyticsTabNavKey> {
                AnalyticsScreen(
                    navigationItems = navigationItems,
                    onTabSelected = ::selectTab,
                )
            }
            entry<SubscriptionNavKey> {
                SubscriptionScreen(onBack = ::navigateBack)
            }
            entry<ProfileNavKey> {
                ProfileScreen(
                    onBack = ::navigateBack,
                    onLogout = onLogout,
                    onOpenSubscription = {
                        if (backStack.lastOrNull() !is SubscriptionNavKey) {
                            backStack.add(SubscriptionNavKey)
                        }
                    },
                )
            }
        },
    )
}

@AppScreenPreviews
@Composable
private fun AppNavGraphPreview() {
    AppBasePreview {
        AppNavGraph()
    }
}
