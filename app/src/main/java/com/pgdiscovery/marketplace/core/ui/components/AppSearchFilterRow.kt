package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.modifiers.clickableWithoutRipple
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Shared search field used alone (e.g. filter sheets) or inside [AppSearchFilterRow].
 */
@Composable
fun AppSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
    clearContentDescription: String = stringResource(R.string.customers_clear_search_cd),
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors
    val shape = MaterialTheme.shapes.medium
    val searchIconSize = spacing.lg - spacing.xs

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(spacing.xl + spacing.sm + spacing.xs)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(width = 1.dp, color = colors.borderSubtle, shape = shape)
            .padding(horizontal = spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm + spacing.xxs),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_search_customers),
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(searchIconSize),
        )
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                inner()
            },
        )
        if (query.isNotEmpty()) {
            Icon(
                painter = painterResource(R.drawable.ic_close_circle),
                contentDescription = clearContentDescription,
                tint = colors.textPrimary,
                modifier = Modifier
                    .size(searchIconSize)
                    .clickableWithoutRipple(onClick = onClearClick),
            )
        }
    }
}

/**
 * Shared search field + filter icon row used by Customers, Sales, and future list screens.
 *
 * Filter badge appears when [filterBadgeCount] > 0. Callers own filter-sheet behavior.
 */
@Composable
fun AppSearchFilterRow(
    query: String,
    placeholder: String,
    filterBadgeCount: Int,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
    clearContentDescription: String = stringResource(R.string.customers_clear_search_cd),
    filterContentDescription: String = stringResource(R.string.customers_filter_cd),
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors
    val shape = MaterialTheme.shapes.medium
    val searchIconSize = spacing.lg - spacing.xs

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md - spacing.xs),
    ) {
        AppSearchField(
            query = query,
            placeholder = placeholder,
            onQueryChange = onQueryChange,
            onClearClick = onClearClick,
            clearContentDescription = clearContentDescription,
            modifier = Modifier.weight(1f),
        )

        val filtersApplied = filterBadgeCount > 0
        // Figma `Customers / Filter · Applied`: 44×44, surfaceSubtle, optional primary border + badge.
        // Do not clip the outer box — that cuts off the top-end count badge.
        Box(
            modifier = Modifier
                .size(spacing.xl + spacing.sm + spacing.xs)
                .background(color = colors.surfaceSubtle, shape = shape)
                .then(
                    if (filtersApplied) {
                        Modifier.border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = shape,
                        )
                    } else {
                        Modifier
                    },
                )
                .clickableWithoutRipple(onClick = onFilterClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_filter_customers),
                contentDescription = filterContentDescription,
                tint = if (filtersApplied) {
                    MaterialTheme.colorScheme.primary
                } else {
                    colors.textPrimary
                },
                modifier = Modifier.size(searchIconSize),
            )
            if (filtersApplied) {
                val badgeSize = spacing.md - spacing.xxs
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(badgeSize)
                        .clip(RoundedCornerShape(spacing.sm - spacing.xxs))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = filterBadgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            lineHeight = 10.sp,
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@AppComponentPreviews
@Composable
private fun AppSearchFieldPreview() {
    AppBasePreview {
        AppSearchField(
            query = "",
            placeholder = "Search…",
            onQueryChange = {},
            onClearClick = {},
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppSearchFilterRowPreview() {
    AppBasePreview {
        AppSearchFilterRow(
            query = "",
            placeholder = "Search…",
            filterBadgeCount = 0,
            onQueryChange = {},
            onClearClick = {},
            onFilterClick = {},
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppSearchFilterRowWithBadgePreview() {
    AppBasePreview {
        AppSearchFilterRow(
            query = "Amit",
            placeholder = "Search…",
            filterBadgeCount = 2,
            onQueryChange = {},
            onClearClick = {},
            onFilterClick = {},
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}
