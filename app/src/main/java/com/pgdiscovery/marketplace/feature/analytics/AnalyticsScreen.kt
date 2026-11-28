package com.pgdiscovery.marketplace.feature.analytics

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.navigation.AnalyticsTabNavKey
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.feature.owner.OwnerFeaturePlaceholder
import com.pgdiscovery.marketplace.feature.owner.OwnerMainTabScaffold

@Composable
fun AnalyticsScreen(
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
) {
    OwnerMainTabScaffold(
        title = stringResource(R.string.nav_analytics),
        tabKey = AnalyticsTabNavKey,
        navigationItems = navigationItems,
        onTabSelected = onTabSelected,
    ) {
        AnalyticsContent()
    }
}

@Composable
fun AnalyticsContent() {
    OwnerFeaturePlaceholder(
        titleRes = R.string.analytics_placeholder_title,
        subtitleRes = R.string.analytics_placeholder_subtitle,
    )
}

@AppScreenPreviews
@Composable
private fun AnalyticsScreenPreview() {
    AppBasePreview {
        AnalyticsScreen(
            navigationItems = mainAppNavigationItems(),
            onTabSelected = {},
        )
    }
}
