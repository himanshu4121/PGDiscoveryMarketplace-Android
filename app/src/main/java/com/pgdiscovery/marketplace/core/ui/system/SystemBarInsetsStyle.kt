package com.pgdiscovery.marketplace.core.ui.system

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Forces dark status / navigation bar icons (clock, battery, etc.) for light canvases
 * such as Splash and Login.
 */
@Composable
fun DarkSystemBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    val activity = view.context as? ComponentActivity ?: return

    SideEffect {
        activity.applyDarkSystemBarIcons()
    }
}

fun ComponentActivity.applyDarkSystemBarIcons() {
    val transparent = Color.TRANSPARENT
    // SystemBarStyle.light → dark icons on a light background.
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.light(transparent, transparent),
        navigationBarStyle = SystemBarStyle.light(transparent, transparent),
    )
    WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = true
        isAppearanceLightNavigationBars = true
    }
}
