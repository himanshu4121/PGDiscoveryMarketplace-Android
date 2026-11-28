package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.baseshimmer.SkeletonBox
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Common Top App Bar for detail screens (Sales Order Details, Project Details, Delivery Details, etc.).
 *
 * Features:
 * - Back button with standard 44dp touch target + title
 * - Dynamic pill status badge with leading dot
 * - Optional 3-dot overflow menu or custom trailing actions
 * - Edge-to-edge status bars insets handling
 * - Pinned bottom hairline divider
 */
@Composable
fun AppDetailTopBar(
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    statusText: String? = null,
    statusContainerColor: Color = Color.Unspecified,
    statusContentColor: Color = Color.Unspecified,
    navigationIconContentDescription: String = stringResource(R.string.delivery_back_cd),
    isOverflowOpen: Boolean = false,
    onToggleOverflow: ((Boolean) -> Unit)? = null,
    overflowMenuContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    statusUppercase: Boolean = true,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = spacing.none,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spacing.xxl + spacing.sm)
                    .padding(horizontal = spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Left: Back button + Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm + spacing.xxs),
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(spacing.xl + spacing.sm),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = navigationIconContentDescription,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(spacing.lg),
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                    )
                }

                // Right: Status Badge + Overflow / Trailing Actions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    if (!statusText.isNullOrBlank()) {
                        AppDetailStatusBadge(
                            text = statusText,
                            containerColor = statusContainerColor,
                            contentColor = statusContentColor,
                            uppercase = statusUppercase,
                        )
                    }

                    if (trailingContent != null) {
                        trailingContent()
                    } else if (overflowMenuContent != null && onToggleOverflow != null) {
                        Box {
                            IconButton(
                                onClick = { onToggleOverflow(true) },
                                modifier = Modifier.size(spacing.xl + spacing.sm),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreHoriz,
                                    contentDescription = stringResource(R.string.sales_details_more_options),
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(spacing.lg),
                                )
                            }

                            DropdownMenu(
                                expanded = isOverflowOpen,
                                onDismissRequest = { onToggleOverflow(false) },
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(
                                        1.dp,
                                        colors.borderSubtle,
                                        RoundedCornerShape(spacing.sm + spacing.xs)
                                    ),
                            ) {
                                overflowMenuContent()
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.borderSubtle)
        }
    }
}

/**
 * Reusable dynamic status badge with leading dot.
 */
@Composable
fun AppDetailStatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    uppercase: Boolean = true,
    showDot: Boolean=false
) {
    val spacing = MaterialTheme.spacing

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = spacing.sm + spacing.xxs, vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(spacing.xs + spacing.xxs)
                    .clip(CircleShape)
                    .background(contentColor),
            )
        }
        Text(
            text = if (uppercase) text.uppercase() else text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            maxLines = 1,
        )
    }
}

/**
 * Top bar displayed during initial loading or error state for detail screens.
 */
@Composable
fun AppDetailLoadingTopBar(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    navigationIconContentDescription: String = stringResource(R.string.delivery_back_cd),
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = spacing.none,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spacing.xxl + spacing.sm)
                    .padding(horizontal = spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm + spacing.xxs),
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(spacing.xl + spacing.sm),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = navigationIconContentDescription,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(spacing.lg),
                        )
                    }
                    SkeletonBox(
                        modifier = Modifier.height(spacing.md + spacing.xs),
                        width = spacing.xxxl + spacing.xxl - spacing.xxs,
                    )
                }

                SkeletonBox(
                    modifier = Modifier.height(spacing.lg + spacing.xxs),
                    width = spacing.xxl + spacing.xl,
                )
            }
            HorizontalDivider(color = colors.borderSubtle)
        }
    }
}

@AppComponentPreviews
@Composable
private fun AppDetailTopBarPreview() {
    AppBasePreview {
        AppDetailTopBar(
            title = "PRJ-2026-0148",
            statusText = "Confirmed",
            statusContainerColor = MaterialTheme.appColors.statusConfirmedContainer,
            statusContentColor = MaterialTheme.appColors.statusConfirmed,
            onNavigateBack = {},
            isOverflowOpen = false,
            onToggleOverflow = {},
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppDetailLoadingTopBarPreview() {
    AppBasePreview {
        AppDetailLoadingTopBar(
            onNavigateBack = {},
        )
    }
}
