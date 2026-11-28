package com.pgdiscovery.marketplace.feature.subscription

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.ui.components.AppTopBar
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.core.ui.scaffold.AppScaffold
import com.pgdiscovery.marketplace.feature.owner.OwnerFeaturePlaceholder

@Composable
fun SubscriptionScreen(
    onBack: () -> Unit = {},
) {
    AppScaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.nav_subscription),
                onNavigateBack = onBack,
            )
        },
    ) { padding, _ ->
        OwnerFeaturePlaceholder(
            titleRes = R.string.subscription_placeholder_title,
            subtitleRes = R.string.subscription_placeholder_subtitle,
            modifier = Modifier.padding(padding),
        )
    }
}

@AppScreenPreviews
@Composable
private fun SubscriptionScreenPreview() {
    AppBasePreview {
        SubscriptionScreen()
    }
}
