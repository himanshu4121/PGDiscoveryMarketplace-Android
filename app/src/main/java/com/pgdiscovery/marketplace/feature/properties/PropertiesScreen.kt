package com.pgdiscovery.marketplace.feature.properties

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.CollectEffect
import com.pgdiscovery.marketplace.core.base.collectUi
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.navigation.PropertiesTabNavKey
import com.pgdiscovery.marketplace.core.ui.components.AppEmptyView
import com.pgdiscovery.marketplace.core.ui.components.AppPrimaryButton
import com.pgdiscovery.marketplace.core.ui.components.AppSurfaceCard
import com.pgdiscovery.marketplace.core.ui.components.AppTonalButton
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.data.owner.OwnerPropertySummary
import com.pgdiscovery.marketplace.feature.owner.OwnerMainTabScaffold
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PropertiesScreen(
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
    viewModel: PropertiesViewModel = hiltViewModel(),
) {
    val state by viewModel.collectUi()
    val context = LocalContext.current

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is PropertiesEffect.ShowMessage -> {
                Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    OwnerMainTabScaffold(
        title = stringResource(R.string.nav_properties),
        tabKey = PropertiesTabNavKey,
        navigationItems = navigationItems,
        onTabSelected = onTabSelected,
    ) {
        PropertiesContent(
            state = state,
            onEvent = viewModel::onEvent,
        )
    }
}

@Composable
fun PropertiesContent(
    state: PropertiesState,
    onEvent: (PropertiesEvent) -> Unit,
) {
    val spacing = MaterialTheme.spacing

    if (state.properties.isEmpty()) {
        AppEmptyView(
            title = stringResource(R.string.properties_empty_title),
            description = stringResource(R.string.properties_empty_subtitle),
            actionLabel = stringResource(R.string.properties_empty_action),
            onAction = { onEvent(PropertiesEvent.AddPg) },
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = spacing.md,
            vertical = spacing.sm,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.properties_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.appColors.textPrimary,
                )
                AppPrimaryButton(
                    text = stringResource(R.string.dashboard_add_pg),
                    onClick = { onEvent(PropertiesEvent.AddPg) },
                    fillMaxWidth = false,
                    height = spacing.xl + spacing.sm,
                    contentPadding = PaddingValues(
                        horizontal = spacing.md,
                        vertical = 0.dp,
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(spacing.md),
                        )
                    },
                )
            }
        }
        items(state.properties, key = { it.id }) { property ->
            PropertyCard(
                property = property,
                vacancyExpanded = state.expandedVacancyPropertyId == property.id,
                onViewListing = { onEvent(PropertiesEvent.ViewListing(property.id)) },
                onEdit = { onEvent(PropertiesEvent.EditProperty(property.id)) },
                onToggleVacancy = { onEvent(PropertiesEvent.ToggleVacancyEditor(property.id)) },
                onAdjustVacancy = { roomType, delta ->
                    onEvent(PropertiesEvent.AdjustVacancy(property.id, roomType, delta))
                },
            )
        }
        item { Spacer(modifier = Modifier.height(spacing.md)) }
    }
}

@Composable
private fun PropertyCard(
    property: OwnerPropertySummary,
    vacancyExpanded: Boolean,
    onViewListing: () -> Unit,
    onEdit: () -> Unit,
    onToggleVacancy: () -> Unit,
    onAdjustVacancy: (roomType: String, delta: Int) -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val currency = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    AppSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 96.dp, height = 80.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.appColors.surfaceTinted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_properties),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(spacing.lg),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = property.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.appColors.textPrimary,
                        )
                        Text(
                            text = stringResource(
                                R.string.properties_area_gender,
                                property.area,
                                property.gender,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.appColors.textSecondary,
                            modifier = Modifier.padding(top = spacing.xxs),
                        )
                    }
                    PropertyStatusChip(property.status)
                }
                Row(
                    modifier = Modifier.padding(top = spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val available = property.availableBeds
                    Text(
                        text = if (available > 0) {
                            stringResource(R.string.dashboard_beds_available, available)
                        } else {
                            stringResource(R.string.dashboard_beds_full)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = if (available > 0) {
                            MaterialTheme.appColors.success
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.appColors.textTertiary,
                    )
                    Text(
                        text = stringResource(
                            R.string.properties_price_mo,
                            currency.format(property.minPrice),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.appColors.textTertiary,
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.appColors.textTertiary,
                    )
                    Text(
                        text = stringResource(R.string.properties_reviews, property.reviewCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.appColors.textTertiary,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(top = spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AppTonalButton(
                text = stringResource(R.string.properties_view_listing),
                onClick = onViewListing,
                fillMaxWidth = false,
                height = spacing.xl,
                contentPadding = PaddingValues(horizontal = spacing.md, vertical = 0.dp),
            )
            AppTonalButton(
                text = stringResource(R.string.properties_edit),
                onClick = onEdit,
                fillMaxWidth = false,
                height = spacing.xl,
                contentPadding = PaddingValues(horizontal = spacing.md, vertical = 0.dp),
                containerColor = MaterialTheme.appColors.surfaceTinted,
            )
            AppTonalButton(
                text = stringResource(R.string.properties_update_vacancy),
                onClick = onToggleVacancy,
                fillMaxWidth = false,
                height = spacing.xl,
                contentPadding = PaddingValues(horizontal = spacing.md, vertical = 0.dp),
            )
        }

        if (vacancyExpanded) {
            Spacer(modifier = Modifier.height(spacing.sm))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.appColors.surfaceBase, MaterialTheme.shapes.medium)
                    .border(1.dp, MaterialTheme.appColors.borderSubtle, MaterialTheme.shapes.medium)
                    .padding(spacing.sm + spacing.xs),
            ) {
                property.rooms.forEach { room ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = spacing.xs),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = room.type,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.appColors.textSecondary,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onAdjustVacancy(room.type, -1) },
                                enabled = room.availableBeds > 0,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Text("-", color = MaterialTheme.appColors.textPrimary)
                            }
                            Text(
                                text = room.availableBeds.toString(),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.appColors.textPrimary,
                                modifier = Modifier.width(24.dp),
                            )
                            IconButton(
                                onClick = { onAdjustVacancy(room.type, 1) },
                                enabled = room.availableBeds < room.totalBeds,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Text("+", color = MaterialTheme.appColors.textPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PropertyStatusChip(status: String) {
    val (bg, fg) = when (status) {
        "Published" -> MaterialTheme.appColors.successContainer to MaterialTheme.appColors.success
        "Draft" -> MaterialTheme.appColors.warningContainer to MaterialTheme.appColors.warning
        "Paused" -> MaterialTheme.appColors.surfaceSubtle to MaterialTheme.appColors.textSecondary
        "Pending" -> MaterialTheme.appColors.infoContainer to MaterialTheme.appColors.info
        "Rejected" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        else -> MaterialTheme.appColors.surfaceSubtle to MaterialTheme.appColors.textSecondary
    }
    val label = when (status) {
        "Published" -> stringResource(R.string.property_status_published)
        "Draft" -> stringResource(R.string.property_status_draft)
        "Paused" -> stringResource(R.string.property_status_paused)
        "Pending" -> stringResource(R.string.property_status_pending)
        "Rejected" -> stringResource(R.string.property_status_rejected)
        else -> status
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = fg,
        modifier = Modifier
            .background(bg, MaterialTheme.shapes.small)
            .padding(
                horizontal = MaterialTheme.spacing.sm,
                vertical = MaterialTheme.spacing.xxs,
            ),
    )
}

@AppScreenPreviews
@Composable
private fun PropertiesScreenPreview() {
    AppBasePreview {
        PropertiesScreen(
            navigationItems = mainAppNavigationItems(),
            onTabSelected = {},
        )
    }
}
