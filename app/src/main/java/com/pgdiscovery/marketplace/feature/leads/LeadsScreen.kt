package com.pgdiscovery.marketplace.feature.leads

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.CollectEffect
import com.pgdiscovery.marketplace.core.base.collectUi
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.navigation.LeadsTabNavKey
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.ui.components.AppEmptyView
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.feature.owner.OwnerLeadCard
import com.pgdiscovery.marketplace.feature.owner.OwnerMainTabScaffold

@Composable
fun LeadsScreen(
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
    viewModel: LeadsViewModel = hiltViewModel(),
) {
    val state by viewModel.collectUi()
    val context = LocalContext.current

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is LeadsEffect.DialPhone -> {
                context.startActivity(
                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91${effect.phone}")),
                )
            }
            is LeadsEffect.OpenWhatsApp -> {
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
            is LeadsEffect.ShowMessage -> {
                Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    OwnerMainTabScaffold(
        title = stringResource(R.string.nav_leads),
        tabKey = LeadsTabNavKey,
        navigationItems = navigationItems,
        onTabSelected = onTabSelected,
    ) {
        LeadsContent(
            state = state,
            onEvent = viewModel::onEvent,
        )
    }
}

@Composable
fun LeadsContent(
    state: LeadsState,
    onEvent: (LeadsEvent) -> Unit,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.md),
    ) {
        Text(
            text = stringResource(R.string.leads_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.appColors.textPrimary,
            modifier = Modifier.padding(top = spacing.sm, bottom = spacing.sm),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            state.tabCounts.forEach { tabCount ->
                LeadFilterChip(
                    label = tabCount.tab.label(),
                    count = tabCount.count,
                    selected = state.selectedTab == tabCount.tab,
                    onClick = { onEvent(LeadsEvent.SelectTab(tabCount.tab)) },
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        if (state.leads.isEmpty()) {
            AppEmptyView(
                title = stringResource(R.string.leads_empty_title),
                description = stringResource(R.string.leads_empty_subtitle),
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                items(state.leads, key = { it.id }) { lead ->
                    OwnerLeadCard(
                        lead = lead,
                        onCall = { onEvent(LeadsEvent.CallLead(lead.userPhone)) },
                        onWhatsApp = { onEvent(LeadsEvent.WhatsAppLead(lead)) },
                        onMarkContacted = { onEvent(LeadsEvent.MarkContacted(lead.id)) },
                        onScheduleVisit = { onEvent(LeadsEvent.ScheduleVisit(lead.id)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LeadFilterChip(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val bg = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val fg = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.appColors.textSecondary
    }
    Row(
        modifier = Modifier
            .background(bg, MaterialTheme.shapes.medium)
            .then(
                if (selected) {
                    Modifier
                } else {
                    Modifier.border(1.dp, MaterialTheme.appColors.borderDefault, MaterialTheme.shapes.medium)
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = fg,
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = fg.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun LeadsFilterTab.label(): String = when (this) {
    LeadsFilterTab.All -> stringResource(R.string.leads_tab_all)
    LeadsFilterTab.New -> stringResource(R.string.lead_status_new)
    LeadsFilterTab.Contacted -> stringResource(R.string.lead_status_contacted)
    LeadsFilterTab.VisitScheduled -> stringResource(R.string.lead_status_visit_scheduled)
    LeadsFilterTab.Converted -> stringResource(R.string.lead_status_converted)
    LeadsFilterTab.Closed -> stringResource(R.string.lead_status_closed)
}

@AppScreenPreviews
@Composable
private fun LeadsScreenPreview() {
    AppBasePreview {
        LeadsScreen(
            navigationItems = mainAppNavigationItems(),
            onTabSelected = {},
        )
    }
}
