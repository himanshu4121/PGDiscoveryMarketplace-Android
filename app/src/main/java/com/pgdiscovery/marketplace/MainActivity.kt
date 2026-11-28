package com.pgdiscovery.marketplace

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pgdiscovery.marketplace.core.designsystem.theme.ComposeBaseTheme
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.inappupdate.InAppUpdateController
import com.pgdiscovery.marketplace.core.inappupdate.InAppUpdateHost
import com.pgdiscovery.marketplace.core.locale.AppLocaleController
import com.pgdiscovery.marketplace.core.locale.LanguagePreferences
import com.pgdiscovery.marketplace.core.locale.LocaleManager
import com.pgdiscovery.marketplace.core.logging.AppLogger
import com.pgdiscovery.marketplace.core.navigation.AppNavGraph
import com.pgdiscovery.marketplace.core.navigation.AuthNavGraph
import com.pgdiscovery.marketplace.core.permission.AppPermissionHost
import com.pgdiscovery.marketplace.core.rbac.ForbiddenAccessBus
import com.pgdiscovery.marketplace.core.rbac.LocalUserSession
import com.pgdiscovery.marketplace.core.rbac.RbacSessionCoordinator
import com.pgdiscovery.marketplace.core.rbac.UserSessionManager
import com.pgdiscovery.marketplace.core.rbac.rememberUserSession
import com.pgdiscovery.marketplace.core.ui.background.AppBrandedSurface
import com.pgdiscovery.marketplace.feature.auth.StaticAuthSession
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

private enum class AppPhase {
    Splash,
    Auth,
    Main,
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appLocaleController: AppLocaleController

    @Inject
    lateinit var inAppUpdateController: InAppUpdateController

    @Inject
    lateinit var userSessionManager: UserSessionManager

    @Inject
    lateinit var forbiddenAccessBus: ForbiddenAccessBus

    @Inject
    lateinit var rbacSessionCoordinator: RbacSessionCoordinator

    override fun attachBaseContext(newBase: Context) {
        // Dark mode is currently not supported; enforce UI_MODE_NIGHT_NO at configuration level.
        val baseConfig = newBase.resources.configuration
        val lightConfig = Configuration(baseConfig).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_NO
        }
        val lightContext = newBase.createConfigurationContext(lightConfig)
        super.attachBaseContext(LocaleManager.wrap(lightContext))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        val configToApply = Configuration(newConfig).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_NO
        }

        val language = LanguagePreferences.read(this)
        val localizedConfig = LocaleManager.updateConfiguration(
            baseConfig = configToApply,
            language = language,
        )
        super.onConfigurationChanged(localizedConfig)
        LocaleManager.applyToResources(this, language)

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        val composeReady = AtomicBoolean(false)
        splashScreen.setKeepOnScreenCondition { !composeReady.get() }
        splashScreen.setOnExitAnimationListener { provider ->
            provider.remove()
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        super.onCreate(savedInstanceState)

        setContent {
            val language by appLocaleController.language.collectAsStateWithLifecycle()
            val localizedConfiguration = remember(language) {
                LocaleManager.applyToResources(this@MainActivity, language)
                LocaleManager.updateConfiguration(
                    baseConfig = resources.configuration,
                    language = language,
                )
            }

            CompositionLocalProvider(
                LocalConfiguration provides localizedConfiguration,
            ) {
                ComposeBaseTheme(
                    darkTheme = false,
                ) {
                    var phase by remember { mutableStateOf(AppPhase.Splash) }
                    val userSession = rememberUserSession(userSessionManager)
                    val isLoggedIn by StaticAuthSession.isLoggedIn.collectAsStateWithLifecycle()

                    LaunchedEffect(Unit) {
                        StaticAuthSession.refresh()
                        delay(1_200)
                        phase = if (StaticAuthSession.isLoggedIn.value) {
                            AppPhase.Main
                        } else {
                            AppPhase.Auth
                        }
                    }

                    LaunchedEffect(isLoggedIn, phase) {
                        if (phase == AppPhase.Splash) return@LaunchedEffect
                        phase = if (isLoggedIn) AppPhase.Main else AppPhase.Auth
                    }

                    LaunchedEffect(Unit) {
                        forbiddenAccessBus.events.collect {
                            Toast.makeText(
                                this@MainActivity,
                                getString(R.string.error_access_denied),
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    }

                    SideEffect {
                        composeReady.set(true)
                    }

                    LaunchedEffect(phase) {
                        when (phase) {
                            AppPhase.Splash -> AppLogger.setCurrentScreen("Splash Screen")
                            AppPhase.Auth -> AppLogger.setCurrentScreen("Auth Graph")
                            AppPhase.Main -> {
                                AppLogger.setCurrentScreen("Main Screen", "owner graph")
                            }
                        }
                    }

                    CompositionLocalProvider(LocalUserSession provides userSession) {
                        InAppUpdateHost(controller = inAppUpdateController) {
                            AppPermissionHost(requestStartup = phase == AppPhase.Main) {
                                Crossfade(
                                    targetState = phase,
                                    animationSpec = tween(durationMillis = 450),
                                    label = "app_phase_crossfade",
                                ) { currentPhase ->
                                    when (currentPhase) {
                                        AppPhase.Splash -> {
                                            AppBrandedSurface(modifier = Modifier.fillMaxSize()) {
                                                Box(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.app_name),
                                                        style = MaterialTheme.typography.headlineMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                        color = MaterialTheme.appColors.textPrimary,
                                                    )
                                                }
                                            }
                                        }
                                        AppPhase.Auth -> {
                                            AuthNavGraph(
                                                onAuthenticated = {
                                                    // StaticAuthSession.signIn already flipped isLoggedIn
                                                },
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        AppPhase.Main -> {
                                            AppNavGraph(
                                                onLogout = {
                                                    StaticAuthSession.signOut()
                                                    rbacSessionCoordinator.clearLoggedOut()
                                                },
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
