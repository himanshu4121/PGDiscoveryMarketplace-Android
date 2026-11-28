package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.locale.AppLanguage
import com.pgdiscovery.marketplace.core.ui.modifiers.clickableWithoutRipple
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Shared language selector chip used by Login and Home.
 *
 * [compact] shows the ISO-style short code (EN / GU / HI) to match the Home header pill
 * (Figma: white card + subtle border, Mulish Bold 12).
 */
@Composable
fun LanguageSelectorChip(
    selectedLanguage: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors
    val shape = MaterialTheme.shapes.medium
    Row(
        modifier = modifier
            .background(
                color = if (compact) {
                    MaterialTheme.colorScheme.surface
                } else {
                    colors.surfaceSubtle
                },
                shape = shape,
            )
            .then(
                if (compact) {
                    Modifier.border(1.dp, colors.borderSubtle, shape)
                } else {
                    Modifier
                },
            )
            .clickableWithoutRipple(onClick = onClick)
            .padding(
                horizontal = if (compact) spacing.sm + spacing.xxs else spacing.sm + spacing.xs,
                vertical = if (compact) spacing.xs + spacing.xxs else spacing.sm,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            if (compact) spacing.xs + spacing.xxs else spacing.sm,
        ),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_globe),
            contentDescription = stringResource(R.string.language_selector_cd),
            tint = if (compact) {
                MaterialTheme.colorScheme.primary
            } else {
                colors.textSecondary
            },
            modifier = Modifier.size(
                if (compact) spacing.md - spacing.xxs else spacing.md,
            ),
        )
        Text(
            text = if (compact) {
                selectedLanguage.code.uppercase()
            } else {
                stringResource(selectedLanguage.displayNameRes)
            },
            style = if (compact) {
                MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = if (compact) colors.textPrimary else colors.textSecondary,
        )
    }
}

@AppComponentPreviews
@Composable
private fun LanguageSelectorChipPreview() {
    AppBasePreview {
        LanguageSelectorChip(
            selectedLanguage = AppLanguage.ENGLISH,
            onClick = {},
        )
    }
}

@AppComponentPreviews
@Composable
private fun LanguageSelectorChipCompactPreview() {
    AppBasePreview {
        LanguageSelectorChip(
            selectedLanguage = AppLanguage.GUJARATI,
            onClick = {},
            compact = true,
        )
    }
}
