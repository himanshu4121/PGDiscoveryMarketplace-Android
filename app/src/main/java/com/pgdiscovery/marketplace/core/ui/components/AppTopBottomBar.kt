package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Form-screen top bar matching Figma Navigation / App Bar.
 *
 * Left-aligned back + title (Sen Bold 18 / [titleMedium]), bottom hairline divider.
 * Use in [com.pgdiscovery.marketplace.core.ui.scaffold.AppScaffold] `topBar` slot.
 *
 * Prefer this over [AppTopBar] for form / detail flows that follow the Add Customer chrome.
 * [AppTopBar] remains for screens that need the larger title style or no divider.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScreenTopBar(
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    navigationIconContentDescription: String = "Navigate up",
    actions: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    val colors = MaterialTheme.appColors

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
    ) {
        Column {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = navigationIconContentDescription,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(MaterialTheme.spacing.lg)
                        )
                    }
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = colors.textPrimary,
                    navigationIconContentColor = colors.textPrimary,
                    actionIconContentColor = colors.textPrimary,
                ),
                windowInsets = windowInsets,
            )
            HorizontalDivider(color = colors.borderSubtle, thickness = 1.dp)
        }
    }
}

/**
 * Form-screen bottom action bar matching Figma Add Customer chrome.
 *
 * Top hairline divider, primary button with pt 16 / px 24 / pb 8, plus navigation-bar inset.
 * Use in [com.pgdiscovery.marketplace.core.ui.scaffold.AppScaffold] `bottomBar` slot.
 */
@Composable
fun AppScreenBottomBar(
    primaryText: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    primaryLoading: Boolean = false,
    primaryEnabled: Boolean = true,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = colors.borderSubtle, thickness = 1.dp)
            AppPrimaryButton(
                text = primaryText,
                onClick = onPrimaryClick,
                loading = primaryLoading,
                enabled = primaryEnabled,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(
                        start = spacing.lg,
                        end = spacing.lg,
                        top = spacing.md,
                        bottom = spacing.sm,
                    ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@AppComponentPreviews
@Composable
private fun AppScreenTopBarPreview() {
    AppBasePreview {
        AppScreenTopBar(
            title = stringResource(R.string.add_customer_title),
            onNavigateBack = {},
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppScreenBottomBarPreview() {
    AppBasePreview {
        AppScreenBottomBar(
            primaryText = stringResource(R.string.add_customer_save),
            onPrimaryClick = {},
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppScreenBottomBarLoadingPreview() {
    AppBasePreview {
        AppScreenBottomBar(
            primaryText = stringResource(R.string.add_customer_save),
            onPrimaryClick = {},
            primaryLoading = true,
        )
    }
}
