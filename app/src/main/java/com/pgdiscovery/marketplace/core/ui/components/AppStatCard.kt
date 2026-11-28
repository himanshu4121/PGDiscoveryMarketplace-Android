package com.pgdiscovery.marketplace.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews
import com.pgdiscovery.marketplace.R

enum class AppStatAccent {
    Blue,
    Green,
    Orange,
    Purple,
}

@Composable
fun AppStatCard(
    label: String,
    value: String,
    @DrawableRes iconRes: Int,
    accent: AppStatAccent,
    modifier: Modifier = Modifier,
    trendLabel: String? = null,
) {
    val spacing = MaterialTheme.spacing
    val (iconBg, iconTint) = when (accent) {
        AppStatAccent.Blue -> MaterialTheme.appColors.surfaceTinted to MaterialTheme.colorScheme.primary
        AppStatAccent.Green -> MaterialTheme.appColors.successContainer to MaterialTheme.appColors.success
        AppStatAccent.Orange -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.tertiary
        AppStatAccent.Purple -> MaterialTheme.appColors.infoContainer to MaterialTheme.appColors.info
    }

    AppSurfaceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconBg, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.appColors.textSecondary,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.appColors.textPrimary,
                    modifier = Modifier.padding(top = spacing.xxs),
                )
                if (trendLabel != null) {
                    Text(
                        text = trendLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.appColors.success,
                        modifier = Modifier.padding(top = spacing.xs, bottom = spacing.xxs),
                    )
                }
            }
        }
    }
}

@AppComponentPreviews
@Composable
private fun AppStatCardPreview() {
    AppBasePreview {
        AppStatCard(
            label = "Active PGs",
            value = "2",
            iconRes = R.drawable.ic_nav_properties,
            accent = AppStatAccent.Blue,
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}
