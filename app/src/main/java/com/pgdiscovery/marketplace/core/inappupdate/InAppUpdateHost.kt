package com.pgdiscovery.marketplace.core.inappupdate

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * App-level host for Google Play in-app updates.
 *
 * Wires lifecycle and the Activity Result launcher into [InAppUpdateController].
 * All user-facing update UI is provided by the Play In-App Updates system
 * (consent dialog, immediate full-screen flow, and completeUpdate restart screen).
 * Place this inside [com.pgdiscovery.marketplace.core.designsystem.theme.ComposeBaseTheme].
 */
@Composable
fun InAppUpdateHost(
    controller: InAppUpdateController,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    val updateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        controller.onUpdateFlowResult(result.resultCode)
    }
    val launcherState = rememberUpdatedState(updateLauncher)
    val controllerState = rememberUpdatedState(controller)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                controllerState.value.onHostResumed(launcherState.value)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        content()
    }
}
