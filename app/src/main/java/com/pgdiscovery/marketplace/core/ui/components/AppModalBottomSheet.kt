package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.modifiers.clickableWithoutRipple
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Shared modal bottom sheet used across the app.
 *
 * Provides a common header: left-side [title], optional [appliedCountLabel]
 * pill (Filters sheet only), and right-side close icon in a circular container.
 * A divider sits directly under the header. Screens supply body content and
 * dismiss/actions only — do not configure [ModalBottomSheet] styling, drag
 * handle, shape, or colors separately on each screen.
 *
 * @param contentHorizontalPadding Horizontal padding around [content].
 *   Pass `0.dp` when the sheet body needs edge-to-edge sections (e.g. Filters).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppModalBottomSheet(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    isFromFilter: Boolean = false,
    fillMaxHeight: Boolean = false,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    appliedCountLabel: String? = null,
    contentHorizontalPadding: Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors
    val resolvedContentPadding = contentHorizontalPadding ?: spacing.md
    // Figma Filter Header: h 56.
    val headerHeight = spacing.xxl + spacing.sm

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = spacing.sm + spacing.xs, bottom = spacing.sm)
                    .width(spacing.xl)
                    .height(spacing.xs)
                    .clip(RoundedCornerShape(50))
                    .background(colors.borderDefault)
            )
        },
        modifier = modifier
            .statusBarsPadding()
            .then(if (fillMaxHeight) Modifier.fillMaxHeight() else Modifier),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillMaxHeight) Modifier.fillMaxHeight() else Modifier)
                .padding(bottom = spacing.sm),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight)
                    .padding(horizontal = spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                        ),
                        color = colors.textPrimary,
                    )
                    if (!appliedCountLabel.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(
                                    horizontal = spacing.sm,
                                    vertical = spacing.xs,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = appliedCountLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(spacing.xl + spacing.sm)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceSubtle)
                        .clickableWithoutRipple(onClick = onDismissRequest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.bottom_sheet_close_cd),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(spacing.md),
                    )
                }
            }

            if (isFromFilter) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = colors.borderDefault,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fillMaxHeight) Modifier.weight(1f) else Modifier)
                    .padding(horizontal = resolvedContentPadding),
                content = content,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@AppComponentPreviews
@Composable
private fun AppModalBottomSheetPreview() {
    AppBasePreview {
        AppModalBottomSheet(
            title = stringResource(R.string.login_forgot_sheet_title),
            onDismissRequest = {},
        ) {
            Text(
                text = stringResource(R.string.login_forgot_sheet_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.appColors.textSecondary,
                modifier = Modifier.padding(top = MaterialTheme.spacing.sm),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@AppComponentPreviews
@Composable
private fun AppModalBottomSheetWithAppliedCountPreview() {
    AppBasePreview {
        AppModalBottomSheet(
            title = stringResource(R.string.customers_filters_title),
            onDismissRequest = {},
            appliedCountLabel = stringResource(R.string.customers_filters_applied_count, 4),
        ) {
            Text(
                text = stringResource(R.string.customers_filters_apply),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.appColors.textSecondary,
                modifier = Modifier.padding(top = MaterialTheme.spacing.sm),
            )
        }
    }
}
