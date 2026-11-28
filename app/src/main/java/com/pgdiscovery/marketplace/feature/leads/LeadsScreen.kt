package com.pgdiscovery.marketplace.feature.leads

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.navigation.LeadsTabNavKey
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.feature.owner.OwnerFeaturePlaceholder
import com.pgdiscovery.marketplace.feature.owner.OwnerMainTabScaffold

@Composable
fun LeadsScreen(
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
) {
    OwnerMainTabScaffold(
        title = stringResource(R.string.nav_leads),
        tabKey = LeadsTabNavKey,
        navigationItems = navigationItems,
        onTabSelected = onTabSelected,
    ) {
        LeadsContent()
    }
}

@Composable
fun LeadsContent() {
    OwnerFeaturePlaceholder(
        titleRes = R.string.leads_placeholder_title,
        subtitleRes = R.string.leads_placeholder_subtitle,
    )
}

@AppScreenPreviews
@Composable
private fun LeadsScreenPreview() {
    AppBasePreview {
        LeadsScreen(
            navigationItems = mainAppNavigationItems(),
            onTabSelected = {},
        )
    }
}
