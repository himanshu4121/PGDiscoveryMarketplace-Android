package com.pgdiscovery.marketplace.feature.properties

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.navigation.PropertiesTabNavKey
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.feature.owner.OwnerFeaturePlaceholder
import com.pgdiscovery.marketplace.feature.owner.OwnerMainTabScaffold

@Composable
fun PropertiesScreen(
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
) {
    OwnerMainTabScaffold(
        title = stringResource(R.string.nav_properties),
        tabKey = PropertiesTabNavKey,
        navigationItems = navigationItems,
        onTabSelected = onTabSelected,
    ) {
        PropertiesContent()
    }
}

@Composable
fun PropertiesContent() {
    OwnerFeaturePlaceholder(
        titleRes = R.string.properties_placeholder_title,
        subtitleRes = R.string.properties_placeholder_subtitle,
    )
}

@AppScreenPreviews
@Composable
private fun PropertiesScreenPreview() {
    AppBasePreview {
        PropertiesScreen(
            navigationItems = mainAppNavigationItems(),
            onTabSelected = {},
        )
    }
}
