package com.pgdiscovery.marketplace.core.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing

/**
 * Native Material 3 Bottom Navigation Bar for compact devices and folded phones.
 *
 * Renders the Main Graph 5-item navigation array with selected/unselected states,
 * badge counters, and unread dots.
 */
@Composable
fun AppBottomNavigationBar(
    items: List<AppNavigationItem>,
    selectedItemId: String,
    onItemSelected: (AppNavigationItem) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
) {
    val colors = MaterialTheme.appColors
    val selectedColor = MaterialTheme.colorScheme.primary
    val unselectedColor = colors.textSecondary

    // Flush rectangle + top divider so the bar does not float over scroll content
    // (large rounded shape + draw.shadow previously overlapped vacancy/lead cards).
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
        shape = RectangleShape,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = colors.borderSubtle,
            )
            NavigationBar(
                containerColor = containerColor,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                items.forEach { item ->
                    val isSelected = item.id == selectedItemId
                    val label = item.resolvedLabel()

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onItemSelected(item) },
                        icon = {
                            NavigationItemIconWithBadge(
                                item = item,
                                isSelected = isSelected,
                                selectedColor = selectedColor,
                                unselectedColor = unselectedColor,
                                accentColor = selectedColor,
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = selectedColor,
                            selectedTextColor = selectedColor,
                            unselectedIconColor = unselectedColor,
                            unselectedTextColor = unselectedColor,
                            // Selection is shown only via icon/text tint — no pill background.
                            indicatorColor = Color.Transparent,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Google-recommended Material 3 Navigation Rail for wide displays, unfolded foldables,
 * and tablets.
 *
 * Destinations are vertically scrollable so short foldable/landscape heights never clip
 * later items (Inventory, More, etc.).
 */
@Composable
fun AppNavigationRail(
    items: List<AppNavigationItem>,
    selectedItemId: String,
    onItemSelected: (AppNavigationItem) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    fab: (@Composable () -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
) {
    val colors = MaterialTheme.appColors
    val selectedColor = MaterialTheme.colorScheme.primary
    val unselectedColor = colors.textSecondary
    val spacing = MaterialTheme.spacing
    val destinationsScrollState = rememberScrollState()

    Surface(
        modifier = modifier
            .fillMaxHeight()
            // Slightly wider than the default 80.dp rail so longer labels (e.g. "Customers")
            // stay readable on foldables without truncating to "Custo...".
            .width(104.dp)
            .shadow(elevation = spacing.sm),
        color = containerColor,
        border = BorderStroke(width = 0.5.dp, color = colors.borderSubtle),
    ) {
        NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = containerColor,
            header = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = spacing.md, bottom = spacing.sm),
                ) {
                    if (header != null) {
                        header()
                    } else {
                        DefaultRailHeader()
                    }
                    if (fab != null) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        fab()
                    }
                }
            },
        ) {
            // weight(1f) is required: NavigationRail's content is a ColumnScope child.
            // Without a bounded height, verticalScroll gets infinite max height and never scrolls,
            // which is why Inventory/More were clipped on short foldable landscape heights.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(destinationsScrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(spacing.md))
                items.forEach { item ->
                    val isSelected = item.id == selectedItemId
                    val label = item.resolvedLabel()

                    NavigationRailItem(
                        selected = isSelected,
                        onClick = { onItemSelected(item) },
                        icon = {
                            NavigationItemIconWithBadge(
                                item = item,
                                isSelected = isSelected,
                                selectedColor = selectedColor,
                                unselectedColor = unselectedColor,
                                accentColor = selectedColor,
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = selectedColor,
                            selectedTextColor = selectedColor,
                            unselectedIconColor = unselectedColor,
                            unselectedTextColor = unselectedColor,
                            // Selection is shown only via icon/text tint — no pill background.
                            indicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier.padding(vertical = spacing.xs),
                    )
                }
                // Keep the last item clear of the screen / gesture edge on short heights.
                Spacer(modifier = Modifier.height(spacing.md))
            }
        }
    }
}

@Composable
private fun NavigationItemIconWithBadge(
    item: AppNavigationItem,
    isSelected: Boolean,
    selectedColor: Color,
    unselectedColor: Color,
    accentColor: Color,
) {
    val iconTint = if (isSelected) selectedColor else unselectedColor
    val contentDescription = item.resolvedContentDescription()

    BadgedBox(
        badge = {
            when {
                item.badgeCount != null -> {
                    Badge(
                        containerColor = accentColor,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Text(
                            text = if (item.badgeCount > 99) {
                                stringResource(R.string.nav_badge_overflow)
                            } else {
                                item.badgeCount.toString()
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
                item.hasBadgeDot -> {
                    Badge(
                        containerColor = accentColor,
                        modifier = Modifier.size(7.dp),
                    )
                }
            }
        },
    ) {
        Icon(
            painter = painterResource(item.iconRes),
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(MaterialTheme.spacing.lg),
        )
    }
}

@Composable
private fun DefaultRailHeader() {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.appColors.borderSubtle),
        modifier = Modifier.size(44.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(MaterialTheme.spacing.xs),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_create_logo),
                contentDescription = stringResource(R.string.app_name),
                tint = Color.Unspecified,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}
