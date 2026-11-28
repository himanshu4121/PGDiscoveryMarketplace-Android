package com.pgdiscovery.marketplace.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.pgdiscovery.marketplace.core.logging.AppLogger
import com.pgdiscovery.marketplace.core.ui.system.DarkSystemBarIcons
import com.pgdiscovery.marketplace.feature.auth.LoginScreen
import com.pgdiscovery.marketplace.feature.auth.OwnerSignupScreen

/**
 * Unauthenticated graph for the static Owner build: Login ↔ Owner Signup.
 */
@Composable
fun AuthNavGraph(
    onAuthenticated: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DarkSystemBarIcons()

    val backStack = rememberNavBackStack(LoginNavKey)

    LaunchedEffect(backStack.lastOrNull()) {
        AppLogger.setCurrentScreen(
            screenName = when (backStack.lastOrNull()) {
                is LoginNavKey -> "Login Screen"
                is OwnerSignupNavKey -> "Owner Signup Screen"
                else -> "Auth Screen"
            },
        )
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier.fillMaxSize(),
        entryProvider = entryProvider {
            entry<LoginNavKey> {
                LoginScreen(
                    onNavigateToMain = onAuthenticated,
                    onNavigateToOwnerSignup = {
                        if (backStack.lastOrNull() !is OwnerSignupNavKey) {
                            backStack.add(OwnerSignupNavKey)
                        }
                    },
                )
            }
            entry<OwnerSignupNavKey> {
                OwnerSignupScreen(
                    onNavigateToLogin = {
                        while (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                    onNavigateToMain = onAuthenticated,
                )
            }
        },
    )
}
