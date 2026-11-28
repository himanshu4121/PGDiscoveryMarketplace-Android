package com.pgdiscovery.marketplace.feature.visits

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.navigation.VisitsTabNavKey
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.feature.owner.OwnerFeaturePlaceholder
import com.pgdiscovery.marketplace.feature.owner.OwnerMainTabScaffold

@Composable
fun VisitsScreen(
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
) {
    OwnerMainTabScaffold(
        title = stringResource(R.string.nav_visits),
        tabKey = VisitsTabNavKey,
        navigationItems = navigationItems,
        onTabSelected = onTabSelected,
    ) {
        VisitsContent()
    }
}

@Composable
fun VisitsContent() {
    OwnerFeaturePlaceholder(
        titleRes = R.string.visits_placeholder_title,
        subtitleRes = R.string.visits_placeholder_subtitle,
    )
}

@AppScreenPreviews
@Composable
private fun VisitsScreenPreview() {
    AppBasePreview {
        VisitsScreen(
            navigationItems = mainAppNavigationItems(),
            onTabSelected = {},
        )
    }
}
