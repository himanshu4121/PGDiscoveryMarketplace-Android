package com.pgdiscovery.marketplace.core.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Composable helper to collect one-shot [UiEffect] side-effects safely.
 * Only collects when the lifecycle state is at least [minActiveState] (default [Lifecycle.State.STARTED])
 * to prevent dropped effects or unwanted reactions while backgrounded.
 */
@Composable
fun <Effect : UiEffect> CollectEffect(
    effect: Flow<Effect>,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    onEffect: suspend (Effect) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(effect, lifecycleOwner, minActiveState) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(minActiveState) {
            withContext(Dispatchers.Main.immediate) {
                effect.collect {
                    onEffect(it)
                }
            }
        }
    }
}
