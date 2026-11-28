package com.pgdiscovery.marketplace.feature.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.pgdiscovery.marketplace.core.ui.components.AppTonalButton
import com.pgdiscovery.marketplace.data.owner.OwnerLeadStatus
import com.pgdiscovery.marketplace.data.owner.OwnerLeadSummary
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OwnerLeadCard(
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
                    OwnerLeadStatusChip(lead.status)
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
                    fillMaxWidth = false,
                    height = spacing.xl,
                    contentPadding = PaddingValues(
                        horizontal = spacing.md,
                        vertical = 0.dp,
                    ),
                    modifier = Modifier.width(140.dp),
                )
                AppTonalButton(
                    text = stringResource(R.string.dashboard_schedule_visit),
                    onClick = onScheduleVisit,
                    fillMaxWidth = false,
                    height = spacing.xl,
                    contentPadding = PaddingValues(
                        horizontal = spacing.md,
                        vertical = 0.dp,
                    ),
                    modifier = Modifier.width(140.dp),
                    containerColor = MaterialTheme.appColors.surfaceTinted,
                )
            }
        }
    }
}

@Composable
fun OwnerLeadStatusChip(status: OwnerLeadStatus) {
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
