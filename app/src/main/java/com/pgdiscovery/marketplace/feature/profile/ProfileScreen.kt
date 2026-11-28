package com.pgdiscovery.marketplace.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.components.AppPrimaryButton
import com.pgdiscovery.marketplace.core.ui.components.AppTopBar
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.core.ui.scaffold.AppScaffold
import com.pgdiscovery.marketplace.feature.auth.StaticAuthSession

@Composable
fun ProfileScreen(
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
) {
    AppScaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.nav_profile),
                onNavigateBack = onBack,
            )
        },
    ) { padding, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(MaterialTheme.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = MaterialTheme.spacing.md,
                alignment = Alignment.CenterVertically,
            ),
        ) {
            Text(
                text = StaticAuthSession.ownerName(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.appColors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = StaticAuthSession.ownerEmail().ifBlank {
                    stringResource(R.string.profile_placeholder_subtitle)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.appColors.textSecondary,
                textAlign = TextAlign.Center,
            )
            AppPrimaryButton(
                text = stringResource(R.string.profile_logout),
                onClick = onLogout,
            )
        }
    }
}

@AppScreenPreviews
@Composable
private fun ProfileScreenPreview() {
    AppBasePreview {
        ProfileScreen()
    }
}
