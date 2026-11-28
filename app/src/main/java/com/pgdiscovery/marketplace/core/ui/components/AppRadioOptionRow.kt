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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Shared circular radio indicator (Figma single-select / language picker).
 */
@Composable
fun AppRadioIndicator(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = MaterialTheme.spacing.lg - MaterialTheme.spacing.xs,
    innerSize: Dp = MaterialTheme.spacing.sm - MaterialTheme.spacing.xxs,
) {
    val colors = MaterialTheme.appColors
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (selected) {
                    Modifier.background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                    )
                } else {
                    Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surface,
                            shape = CircleShape,
                        )
                        .border(
                            width = 1.5.dp,
                            color = colors.borderDefault,
                            shape = CircleShape,
                        )
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(innerSize)
                    .background(
                        color = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape,
                    ),
            )
        }
    }
}

/**
 * Shared single-select option row with label + [AppRadioIndicator].
 *
 * Used by [AppSingleSelectBottomSheet], filter sheets, and other single-choice lists.
 */
@Composable
fun AppRadioOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    rowHeight: Dp = MaterialTheme.spacing.xxl + MaterialTheme.spacing.xs,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight)
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        colors.surfaceBase
                    },
                )
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.RadioButton,
                )
                .padding(horizontal = spacing.md - spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    colors.textPrimary
                },
                modifier = Modifier.weight(1f),
            )
            AppRadioIndicator(selected = selected)
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = colors.borderDefault,
            )
        }
    }
}

@AppComponentPreviews
@Composable
private fun AppRadioOptionRowPreview() {
    AppBasePreview {
        Column {
            AppRadioOptionRow(
                label = "English",
                selected = false,
                onClick = {},
            )
            AppRadioOptionRow(
                label = "Gujarati",
                selected = true,
                onClick = {},
                showDivider = false,
            )
        }
    }
}
