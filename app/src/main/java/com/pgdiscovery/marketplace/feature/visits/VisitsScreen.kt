package com.pgdiscovery.marketplace.feature.visits

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.CollectEffect
import com.pgdiscovery.marketplace.core.base.collectUi
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.navigation.VisitsTabNavKey
import com.pgdiscovery.marketplace.core.ui.components.AppEmptyView
import com.pgdiscovery.marketplace.core.ui.components.AppSurfaceCard
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.data.owner.OwnerVisitStatus
import com.pgdiscovery.marketplace.data.owner.OwnerVisitSummary
import com.pgdiscovery.marketplace.feature.owner.OwnerMainTabScaffold
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun VisitsScreen(
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
    viewModel: VisitsViewModel = hiltViewModel(),
) {
    val state by viewModel.collectUi()
    val context = LocalContext.current

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is VisitsEffect.DialPhone -> {
                context.startActivity(
                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91${effect.phone}")),
                )
            }
        }
    }

    OwnerMainTabScaffold(
        title = stringResource(R.string.nav_visits),
        tabKey = VisitsTabNavKey,
        navigationItems = navigationItems,
        onTabSelected = onTabSelected,
    ) {
        VisitsContent(
            state = state,
            onEvent = viewModel::onEvent,
        )
    }
}

@Composable
fun VisitsContent(
    state: VisitsState,
    onEvent: (VisitsEvent) -> Unit,
) {
    val spacing = MaterialTheme.spacing

    if (state.visits.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = spacing.md),
        ) {
            Text(
                text = stringResource(R.string.visits_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.appColors.textPrimary,
                modifier = Modifier.padding(top = spacing.sm, bottom = spacing.sm),
            )
            AppEmptyView(
                title = stringResource(R.string.visits_empty_title),
                description = stringResource(R.string.visits_empty_subtitle),
                modifier = Modifier.weight(1f),
            )
        }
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
            Text(
                text = stringResource(R.string.visits_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.appColors.textPrimary,
            )
        }
        items(state.visits, key = { it.id }) { visit ->
            VisitCard(
                visit = visit,
                onCall = { onEvent(VisitsEvent.CallVisitor(visit.userPhone)) },
            )
        }
        item { Spacer(modifier = Modifier.height(spacing.md)) }
    }
}

@Composable
private fun VisitCard(
    visit: OwnerVisitSummary,
    onCall: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val dateLabel = remember(visit.date) { formatVisitDate(visit.date) }

    AppSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = visit.userName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.appColors.textPrimary,
                    )
                    VisitStatusChip(visit.status)
                }
                Text(
                    text = visit.propertyName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.appColors.textSecondary,
                    modifier = Modifier.padding(top = spacing.xxs),
                )
                Row(
                    modifier = Modifier.padding(top = spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_nav_visits),
                        contentDescription = null,
                        tint = MaterialTheme.appColors.textSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(
                            R.string.visits_datetime,
                            dateLabel,
                            visit.timeSlot,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.appColors.textPrimary,
                    )
                }
                if (visit.message.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.visits_message_quote, visit.message),
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.appColors.textTertiary,
                        modifier = Modifier.padding(top = spacing.xs),
                    )
                }
            }
            IconButton(onClick = onCall, modifier = Modifier.size(36.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_visits),
                    contentDescription = stringResource(R.string.visits_call_cd),
                    tint = MaterialTheme.appColors.textSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun VisitStatusChip(status: OwnerVisitStatus) {
    val (bg, fg) = when (status) {
        OwnerVisitStatus.Requested -> MaterialTheme.appColors.infoContainer to MaterialTheme.appColors.info
        OwnerVisitStatus.Confirmed -> MaterialTheme.appColors.successContainer to MaterialTheme.appColors.success
        OwnerVisitStatus.Rescheduled -> MaterialTheme.appColors.warningContainer to MaterialTheme.appColors.warning
        OwnerVisitStatus.Completed -> MaterialTheme.appColors.surfaceTinted to MaterialTheme.colorScheme.primary
        OwnerVisitStatus.Cancelled -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        OwnerVisitStatus.NoShow -> MaterialTheme.appColors.surfaceSubtle to MaterialTheme.appColors.textTertiary
    }
    val label = when (status) {
        OwnerVisitStatus.Requested -> stringResource(R.string.visit_status_requested)
        OwnerVisitStatus.Confirmed -> stringResource(R.string.visit_status_confirmed)
        OwnerVisitStatus.Rescheduled -> stringResource(R.string.visit_status_rescheduled)
        OwnerVisitStatus.Completed -> stringResource(R.string.visit_status_completed)
        OwnerVisitStatus.Cancelled -> stringResource(R.string.visit_status_cancelled)
        OwnerVisitStatus.NoShow -> stringResource(R.string.visit_status_no_show)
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

private fun formatVisitDate(isoDate: String): String {
    return runCatching {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(isoDate)
        SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(requireNotNull(parsed))
    }.getOrDefault(isoDate)
}

@AppScreenPreviews
@Composable
private fun VisitsScreenPreview() {
    AppBasePreview {
        VisitsScreen(
            navigationItems = mainAppNavigationItems(),
            onTabSelected = {},
        )
    }
}
