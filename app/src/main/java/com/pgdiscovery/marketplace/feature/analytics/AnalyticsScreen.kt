package com.pgdiscovery.marketplace.feature.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.collectUi
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.navigation.AnalyticsTabNavKey
import com.pgdiscovery.marketplace.core.navigation.MainTabNavKey
import com.pgdiscovery.marketplace.core.ui.components.AppStatAccent
import com.pgdiscovery.marketplace.core.ui.components.AppStatCard
import com.pgdiscovery.marketplace.core.ui.components.AppSurfaceCard
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.mainAppNavigationItems
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.data.owner.OwnerAnalyticsDayPoint
import com.pgdiscovery.marketplace.feature.owner.OwnerMainTabScaffold

@Composable
fun AnalyticsScreen(
    navigationItems: List<AppNavigationItem>,
    onTabSelected: (MainTabNavKey) -> Unit,
    viewModel: AnalyticsViewModel = hiltViewModel(),
) {
    val state by viewModel.collectUi()

    OwnerMainTabScaffold(
        title = stringResource(R.string.nav_analytics),
        tabKey = AnalyticsTabNavKey,
        navigationItems = navigationItems,
        onTabSelected = onTabSelected,
    ) {
        AnalyticsContent(state = state)
    }
}

@Composable
fun AnalyticsContent(
    state: AnalyticsState,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md)
            .padding(top = spacing.sm, bottom = spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Text(
            text = stringResource(R.string.analytics_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.appColors.textPrimary,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AppStatCard(
                label = stringResource(R.string.analytics_stat_profile_views),
                value = state.profileViews,
                iconRes = R.drawable.ic_nav_analytics,
                accent = AppStatAccent.Blue,
                trendLabel = stringResource(
                    R.string.analytics_trend_vs_last_week,
                    state.profileViewsTrendPercent,
                ),
                modifier = Modifier.weight(1f),
            )
            AppStatCard(
                label = stringResource(R.string.analytics_stat_total_leads),
                value = state.totalLeads,
                iconRes = R.drawable.ic_nav_leads,
                accent = AppStatAccent.Orange,
                trendLabel = stringResource(
                    R.string.analytics_trend_vs_last_week,
                    state.totalLeadsTrendPercent,
                ),
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AppStatCard(
                label = stringResource(R.string.analytics_stat_phone_clicks),
                value = state.phoneClicks,
                iconRes = R.drawable.ic_nav_visits,
                accent = AppStatAccent.Green,
                modifier = Modifier.weight(1f),
            )
            AppStatCard(
                label = stringResource(R.string.analytics_stat_whatsapp_clicks),
                value = state.whatsappClicks,
                iconRes = R.drawable.ic_home_bell,
                accent = AppStatAccent.Purple,
                modifier = Modifier.weight(1f),
            )
        }

        AppSurfaceCard {
            Text(
                text = stringResource(R.string.analytics_chart_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.appColors.textPrimary,
            )
            Spacer(modifier = Modifier.height(spacing.md))
            ViewsLeadsBarChart(
                points = state.last7Days,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            ChartLegend()
        }
    }
}

@Composable
private fun ChartLegend() {
    val spacing = MaterialTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendItem(
            color = MaterialTheme.appColors.surfaceTinted,
            label = stringResource(R.string.analytics_legend_views),
        )
        LegendItem(
            color = MaterialTheme.colorScheme.primary,
            label = stringResource(R.string.analytics_legend_leads),
        )
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
) {
    val spacing = MaterialTheme.spacing
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, MaterialTheme.shapes.extraSmall),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.appColors.textSecondary,
        )
    }
}

@Composable
private fun ViewsLeadsBarChart(
    points: List<OwnerAnalyticsDayPoint>,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return

    val spacing = MaterialTheme.spacing
    val primary = MaterialTheme.colorScheme.primary
    val viewsFill = MaterialTheme.appColors.surfaceTinted
    val labelColor = MaterialTheme.appColors.textTertiary
    val maxValue = (points.maxOf { maxOf(it.views, it.leads) }).coerceAtLeast(1)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            val groupCount = points.size
            val groupWidth = size.width / groupCount
            val barGap = 4.dp.toPx()
            val pairGap = 6.dp.toPx()
            val barWidth = ((groupWidth - pairGap) / 2f).coerceAtMost(18.dp.toPx())
            val chartBottom = size.height
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            points.forEachIndexed { index, point ->
                val groupCenter = groupWidth * index + groupWidth / 2f
                val viewsHeight = (point.views / maxValue.toFloat()) * chartBottom * 0.92f
                val leadsHeight = (point.leads / maxValue.toFloat()) * chartBottom * 0.92f

                val viewsLeft = groupCenter - barWidth - barGap / 2f
                val leadsLeft = groupCenter + barGap / 2f

                drawRoundRect(
                    color = viewsFill,
                    topLeft = Offset(viewsLeft, chartBottom - viewsHeight),
                    size = Size(barWidth, viewsHeight),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(viewsLeft, chartBottom - viewsHeight),
                    size = Size(barWidth, viewsHeight),
                    cornerRadius = corner,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(leadsLeft, chartBottom - leadsHeight),
                    size = Size(barWidth, leadsHeight),
                    cornerRadius = corner,
                )
            }
        }
        Spacer(modifier = Modifier.height(spacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            points.forEach { point ->
                Text(
                    text = dayLabel(point.dayKey),
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor,
                )
            }
        }
    }
}

@Composable
private fun dayLabel(dayKey: String): String = when (dayKey) {
    "mon" -> stringResource(R.string.analytics_day_mon)
    "tue" -> stringResource(R.string.analytics_day_tue)
    "wed" -> stringResource(R.string.analytics_day_wed)
    "thu" -> stringResource(R.string.analytics_day_thu)
    "fri" -> stringResource(R.string.analytics_day_fri)
    "sat" -> stringResource(R.string.analytics_day_sat)
    "sun" -> stringResource(R.string.analytics_day_sun)
    else -> dayKey
}

@AppScreenPreviews
@Composable
private fun AnalyticsScreenPreview() {
    AppBasePreview {
        AnalyticsScreen(
            navigationItems = mainAppNavigationItems(),
            onTabSelected = {},
        )
    }
}
