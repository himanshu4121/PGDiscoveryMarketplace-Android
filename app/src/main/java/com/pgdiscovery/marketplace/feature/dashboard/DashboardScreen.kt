package com.pgdiscovery.marketplace.feature.dashboard

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.pgdiscovery.marketplace.core.ui.components.AppPrimaryButton
import com.pgdiscovery.marketplace.core.ui.components.AppStatAccent
import com.pgdiscovery.marketplace.core.ui.components.AppStatCard
import com.pgdiscovery.marketplace.core.ui.components.AppSurfaceCard
import com.pgdiscovery.marketplace.core.ui.components.AppTextButton
import com.pgdiscovery.marketplace.core.ui.components.AppTonalButton
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.data.owner.OwnerLeadStatus
import com.pgdiscovery.marketplace.data.owner.OwnerLeadSummary
import com.pgdiscovery.marketplace.data.owner.OwnerPropertySummary
import com.pgdiscovery.marketplace.feature.owner.OwnerMainTabScaffold
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
    onOpenProfile: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.collectUi()
    val context = LocalContext.current

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            DashboardEffect.NavigateToProperties ->
                onTabSelected(com.pgdiscovery.marketplace.core.navigation.PropertiesTabNavKey)
            DashboardEffect.NavigateToLeads ->
                onTabSelected(com.pgdiscovery.marketplace.core.navigation.LeadsTabNavKey)
            DashboardEffect.NavigateToAddPg -> Unit
            is DashboardEffect.DialPhone -> {
                context.startActivity(
                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91${effect.phone}")),
                )
            }
            is DashboardEffect.OpenWhatsApp -> {
                val uri = Uri.parse(
                    "https://wa.me/91${effect.phone}?text=${Uri.encode(effect.message)}",
                )
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                }.onFailure {
                    Toast.makeText(
                        context,
                        context.getString(R.string.dashboard_whatsapp_unavailable),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            is DashboardEffect.ShowMessage -> {
                Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    OwnerMainTabScaffold(
        title = stringResource(R.string.nav_dashboard),
        tabKey = com.pgdiscovery.marketplace.core.navigation.DashboardTabNavKey,
        navigationItems = navigationItems,
        onTabSelected = onTabSelected,
        actions = {
            IconButton(onClick = onOpenProfile) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_leads),
                    contentDescription = stringResource(R.string.nav_profile),
                    tint = MaterialTheme.appColors.textPrimary,
                )
            }
        },
    ) {
        DashboardContent(
            state = state,
            onEvent = viewModel::onEvent,
        )
    }
}

@Composable
fun DashboardContent(
    state: DashboardState,
    onEvent: (DashboardEvent) -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val data = state.data

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md)
            .padding(top = spacing.sm, bottom = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.dashboard_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.appColors.textPrimary,
                )
                Text(
                    text = stringResource(R.string.dashboard_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.appColors.textSecondary,
                    modifier = Modifier.padding(top = spacing.xxs),
                )
            }
            AppPrimaryButton(
                text = stringResource(R.string.dashboard_add_pg),
                onClick = { onEvent(DashboardEvent.AddPg) },
                modifier = Modifier.width(120.dp),
                height = 40.dp,
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AppStatCard(
                label = stringResource(R.string.dashboard_stat_active_pgs),
                value = data.activePgCount.toString(),
                iconRes = R.drawable.ic_nav_properties,
                accent = AppStatAccent.Blue,
                modifier = Modifier.weight(1f),
            )
            AppStatCard(
                label = stringResource(R.string.dashboard_stat_available_beds),
                value = data.availableBeds.toString(),
                iconRes = R.drawable.ic_nav_dashboard,
                accent = AppStatAccent.Green,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AppStatCard(
                label = stringResource(R.string.dashboard_stat_total_leads),
                value = data.totalLeads.toString(),
                iconRes = R.drawable.ic_nav_leads,
                accent = AppStatAccent.Orange,
                modifier = Modifier.weight(1f),
            )
            AppStatCard(
                label = stringResource(R.string.dashboard_stat_new_leads),
                value = data.newLeads.toString(),
                iconRes = R.drawable.ic_nav_leads,
                accent = AppStatAccent.Purple,
                trendLabel = stringResource(R.string.dashboard_stat_trend),
                modifier = Modifier.weight(1f),
            )
        }

        AppSurfaceCard {
            SectionHeader(
                title = stringResource(R.string.dashboard_quick_vacancy),
                actionLabel = stringResource(R.string.dashboard_manage),
                onAction = { onEvent(DashboardEvent.ManageProperties) },
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            data.properties.take(2).forEach { property ->
                VacancyCard(
                    property = property,
                    onAdjust = { roomType, delta ->
                        onEvent(DashboardEvent.AdjustVacancy(property.id, roomType, delta))
                    },
                    modifier = Modifier.padding(bottom = spacing.sm),
                )
            }
        }

        AppSurfaceCard {
            SectionHeader(
                title = stringResource(R.string.dashboard_recent_leads),
                actionLabel = stringResource(R.string.dashboard_view_all),
                onAction = { onEvent(DashboardEvent.ViewAllLeads) },
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            if (data.recentLeads.isEmpty()) {
                Text(
                    text = stringResource(R.string.dashboard_no_leads),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.appColors.textSecondary,
                )
            } else {
                data.recentLeads.forEach { lead ->
                    LeadCard(
                        lead = lead,
                        onCall = { onEvent(DashboardEvent.CallLead(lead.userPhone)) },
                        onWhatsApp = { onEvent(DashboardEvent.WhatsAppLead(lead)) },
                        onMarkContacted = { onEvent(DashboardEvent.MarkLeadContacted(lead.id)) },
                        onScheduleVisit = { onEvent(DashboardEvent.ScheduleLeadVisit(lead.id)) },
                        modifier = Modifier.padding(bottom = spacing.sm),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.appColors.textPrimary,
        )
        AppTextButton(
            text = actionLabel,
            onClick = onAction,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun VacancyCard(
    property: OwnerPropertySummary,
    onAdjust: (roomType: String, delta: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.appColors.surfaceBase, MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.appColors.borderSubtle, MaterialTheme.shapes.medium)
            .padding(spacing.sm + spacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = property.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.appColors.textPrimary,
                )
                Text(
                    text = property.area,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.appColors.textTertiary,
                )
            }
            val available = property.availableBeds
            Text(
                text = if (available > 0) {
                    stringResource(R.string.dashboard_beds_available, available)
                } else {
                    stringResource(R.string.dashboard_beds_full)
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (available > 0) {
                    MaterialTheme.appColors.success
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier
                    .background(
                        color = if (available > 0) {
                            MaterialTheme.appColors.successContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        shape = MaterialTheme.shapes.small,
                    )
                    .padding(horizontal = spacing.sm, vertical = spacing.xs),
            )
        }
        Spacer(modifier = Modifier.height(spacing.sm))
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
                        onClick = { onAdjust(room.type, -1) },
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
                        onClick = { onAdjust(room.type, 1) },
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

@Composable
private fun LeadCard(
    lead: OwnerLeadSummary,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onMarkContacted: () -> Unit,
    onScheduleVisit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val currency = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.appColors.surfaceBase, MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.appColors.borderSubtle, MaterialTheme.shapes.medium)
            .padding(spacing.sm + spacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = lead.userName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.appColors.textPrimary,
                    )
                    LeadStatusChip(lead.status)
                }
                Text(
                    text = stringResource(
                        R.string.dashboard_lead_meta,
                        lead.roomType,
                        currency.format(lead.budget),
                        lead.moveInDate,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.appColors.textSecondary,
                    modifier = Modifier.padding(top = spacing.xxs),
                )
                Text(
                    text = stringResource(
                        R.string.dashboard_lead_property_ago,
                        lead.propertyName,
                        lead.timeAgo,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.appColors.textTertiary,
                    modifier = Modifier.padding(top = spacing.xxs),
                )
            }
            Row {
                IconButton(onClick = onCall, modifier = Modifier.size(32.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_nav_visits),
                        contentDescription = stringResource(R.string.dashboard_call_cd),
                        tint = MaterialTheme.appColors.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                IconButton(onClick = onWhatsApp, modifier = Modifier.size(32.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_home_bell),
                        contentDescription = stringResource(R.string.dashboard_whatsapp_cd),
                        tint = MaterialTheme.appColors.success,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        if (lead.status == OwnerLeadStatus.New) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                AppTonalButton(
                    text = stringResource(R.string.dashboard_mark_contacted),
                    onClick = onMarkContacted,
                    height = 32.dp,
                    modifier = Modifier.width(140.dp),
                )
                AppTonalButton(
                    text = stringResource(R.string.dashboard_schedule_visit),
                    onClick = onScheduleVisit,
                    height = 32.dp,
                    modifier = Modifier.width(140.dp),
                    containerColor = MaterialTheme.appColors.surfaceTinted,
                )
            }
        }
    }
}

@Composable
private fun LeadStatusChip(status: OwnerLeadStatus) {
    val (bg, fg) = when (status) {
        OwnerLeadStatus.New -> MaterialTheme.appColors.infoContainer to MaterialTheme.appColors.info
        OwnerLeadStatus.Contacted,
        OwnerLeadStatus.VisitScheduled,
        -> MaterialTheme.appColors.warningContainer to MaterialTheme.appColors.warning
        OwnerLeadStatus.Converted -> MaterialTheme.appColors.successContainer to MaterialTheme.appColors.success
        OwnerLeadStatus.Visited -> MaterialTheme.appColors.surfaceSubtle to MaterialTheme.appColors.textSecondary
        OwnerLeadStatus.Closed -> MaterialTheme.appColors.surfaceSubtle to MaterialTheme.appColors.textTertiary
    }
    val label = when (status) {
        OwnerLeadStatus.New -> stringResource(R.string.lead_status_new)
        OwnerLeadStatus.Contacted -> stringResource(R.string.lead_status_contacted)
        OwnerLeadStatus.VisitScheduled -> stringResource(R.string.lead_status_visit_scheduled)
        OwnerLeadStatus.Visited -> stringResource(R.string.lead_status_visited)
        OwnerLeadStatus.Converted -> stringResource(R.string.lead_status_converted)
        OwnerLeadStatus.Closed -> stringResource(R.string.lead_status_closed)
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        color = fg,
        modifier = Modifier
            .background(bg, MaterialTheme.shapes.small)
            .padding(horizontal = MaterialTheme.spacing.sm, vertical = MaterialTheme.spacing.xxs),
    )
}

@AppScreenPreviews
@Composable
private fun DashboardScreenPreview() {
    AppBasePreview {
        DashboardScreen(
            navigationItems = mainAppNavigationItems(),
            onTabSelected = {},
        )
    }
}
