package com.pgdiscovery.marketplace.feature.owner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.navigation.tabId
import com.pgdiscovery.marketplace.core.ui.components.AppTopBar
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.toMainTabNavKey
import com.pgdiscovery.marketplace.core.ui.scaffold.AppScaffold

/**
 * Shared chrome for Owner primary tabs: top bar + adaptive bottom bar / rail.
 */
@Composable
fun OwnerMainTabScaffold(
    title: String,
    tabKey: MainTabNavKey,
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    AppScaffold(
        topBar = {
            AppTopBar(
                title = title,
                actions = actions,
            )
        },
        navigationItems = navigationItems,
        selectedNavigationItemId = tabKey.tabId(),
        onNavigationItemSelected = { item ->
            onTabSelected(item.toMainTabNavKey())
        },
    ) { _, _ ->
        // AppScaffold already applies scaffold/system insets via ScaffoldContentWrapper.
        // Do not re-apply [padding] here — that doubles top/bottom gaps under TopBar / above BottomNav.
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

/**
 * Temporary content shell until each Owner feature is fully implemented.
 */
@Composable
fun OwnerFeaturePlaceholder(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = MaterialTheme.spacing.sm,
            alignment = Alignment.CenterVertically,
        ),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.appColors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.appColors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun OwnerFeaturePlaceholder(
    titleRes: Int,
    subtitleRes: Int,
    modifier: Modifier = Modifier,
) {
    OwnerFeaturePlaceholder(
        title = stringResource(titleRes),
        subtitle = stringResource(subtitleRes),
        modifier = modifier,
    )
}
