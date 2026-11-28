package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Standardized Top App Bar for all app screens.
 *
 * Left-aligned title matching Figma Navigation / App Bar (back + title row).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationIconContentDescription: String = "Navigate up",
    actions: @Composable RowScope.() -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.appColors.textPrimary,
        navigationIconContentColor = MaterialTheme.appColors.textPrimary,
        actionIconContentColor = MaterialTheme.appColors.textPrimary,
    ),
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.appColors.textPrimary,
            )
        },
        navigationIcon = {
            if (onNavigateBack != null) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = navigationIconContentDescription,
                    )
                }
            }
        },
        actions = actions,
        colors = colors,
        modifier = modifier,
        windowInsets = windowInsets,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@AppComponentPreviews
@Composable
private fun AppTopBarWithBackPreview() {
    AppBasePreview {
        AppTopBar(
            title = "Dashboard",
            onNavigateBack = {},
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@AppComponentPreviews
@Composable
private fun AppTopBarRootPreview() {
    AppBasePreview {
        AppTopBar(
            title = "PG Discovery Marketplace",
            onNavigateBack = null,
        )
    }
}

