package com.pgdiscovery.marketplace.core.ui.scaffold

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pgdiscovery.marketplace.core.ui.adaptive.ContainerWidthMode
import com.pgdiscovery.marketplace.core.ui.adaptive.ProvideWindowSizeInfo
import com.pgdiscovery.marketplace.core.ui.adaptive.ResponsiveContainer
import com.pgdiscovery.marketplace.core.ui.adaptive.WindowSizeInfo
import com.pgdiscovery.marketplace.core.ui.adaptive.rememberWindowSizeInfo
import com.pgdiscovery.marketplace.core.ui.navigation.AppBottomNavigationBar
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationItem
import com.pgdiscovery.marketplace.core.ui.navigation.AppNavigationRail

/**
 * Foundation app scaffold for all screens across any feature.
 *
 * Key capabilities:
 * - Automatic window size & foldable posture awareness via [rememberWindowSizeInfo] and [ProvideWindowSizeInfo].
 * - Base structure level adaptive navigation: when [navigationItems] are provided, automatically renders
 *   Google's recommended [AppNavigationRail] on foldable devices, tablets, and wide screens, or native
 *   [AppBottomNavigationBar] on compact phones. Screens do not require any conditional branching.
 * - Integrated portrait-first foldable protection: automatically constrains wide displays to a readable
 *   max width when [autoConstrainWidth] is true, ensuring portrait layouts never look stretched or ugly.
 * - Standard Material 3 slots (topBar, bottomBar, snackbarHost, floatingActionButton).
 * - Full edge-to-edge window inset compliance.
 */
@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    navigationItems: List<AppNavigationItem> = emptyList(),
    selectedNavigationItemId: String? = null,
    onNavigationItemSelected: ((AppNavigationItem) -> Unit)? = null,
    navigationRailHeader: (@Composable () -> Unit)? = null,
    navigationRailFab: (@Composable () -> Unit)? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = Color.Transparent,
    contentColor: Color = contentColorFor(MaterialTheme.colorScheme.background),
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    autoConstrainWidth: Boolean = true,
    containerMode: ContainerWidthMode = ContainerWidthMode.GridBounded,
    content: @Composable BoxScope.(padding: PaddingValues, windowSizeInfo: WindowSizeInfo) -> Unit,
) {
    val windowSizeInfo = rememberWindowSizeInfo()

    ProvideWindowSizeInfo(windowSizeInfo = windowSizeInfo) {
        val hasAdaptiveNavigation = navigationItems.isNotEmpty()
        val isWideOrFoldable = windowSizeInfo.isFoldableOrTablet

        if (hasAdaptiveNavigation && isWideOrFoldable) {
            // Foldable / Tablet / Wide mode: Google's recommended Navigation Rail docked at start
            Row(modifier = modifier.fillMaxSize()) {
                AppNavigationRail(
                    items = navigationItems,
                    selectedItemId = selectedNavigationItemId ?: navigationItems.first().id,
                    onItemSelected = { onNavigationItemSelected?.invoke(it) },
                    header = navigationRailHeader,
                    fab = navigationRailFab,
                )

                Scaffold(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    topBar = topBar,
                    bottomBar = {},
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = floatingActionButton,
                    floatingActionButtonPosition = floatingActionButtonPosition,
                    containerColor = containerColor,
                    contentColor = contentColor,
                    contentWindowInsets = contentWindowInsets,
                ) { innerPadding ->
                    ScaffoldContentWrapper(
                        autoConstrainWidth = autoConstrainWidth,
                        containerMode = containerMode,
                        windowSizeInfo = windowSizeInfo,
                        innerPadding = innerPadding,
                        content = content,
                    )
                }


            }
        } else {
            // Compact Phone mode (or fallback when navigationItems is empty):
            // Uses native bottom navigation bar when navigationItems are present, or custom bottomBar slot
            val effectiveBottomBar: @Composable () -> Unit = when {
                hasAdaptiveNavigation -> {
                    {
                        AppBottomNavigationBar(
                            items = navigationItems,
                            selectedItemId = selectedNavigationItemId ?: navigationItems.first().id,
                            onItemSelected = { onNavigationItemSelected?.invoke(it) },
                        )
                    }
                }

                else -> bottomBar
            }

            Scaffold(
                modifier = modifier.fillMaxSize(),
                topBar = topBar,
                bottomBar = effectiveBottomBar,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                floatingActionButton = floatingActionButton,
                floatingActionButtonPosition = floatingActionButtonPosition,
                containerColor = containerColor,
                contentColor = contentColor,
                contentWindowInsets = contentWindowInsets,
            ) { innerPadding ->
                ScaffoldContentWrapper(
                    autoConstrainWidth = autoConstrainWidth,
                    containerMode = containerMode,
                    windowSizeInfo = windowSizeInfo,
                    innerPadding = innerPadding,
                    content = content,
                )
            }
        }
    }
}

@Composable
private fun ScaffoldContentWrapper(
    autoConstrainWidth: Boolean,
    containerMode: ContainerWidthMode,
    windowSizeInfo: WindowSizeInfo,
    innerPadding: PaddingValues,
    content: @Composable BoxScope.(padding: PaddingValues, windowSizeInfo: WindowSizeInfo) -> Unit,
) {
    if (autoConstrainWidth) {
        ResponsiveContainer(
            windowSizeInfo = windowSizeInfo,
            mode = containerMode,
            gutterColor = Color.Transparent,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            content(innerPadding, windowSizeInfo)
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            content(innerPadding, windowSizeInfo)
        }
    }
}
