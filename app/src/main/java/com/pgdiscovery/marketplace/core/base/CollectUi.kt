package com.pgdiscovery.marketplace.core.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow

/**
 * Standard, lifecycle-aware UI state collection for [StateFlow].
 *
 * Wraps [collectAsStateWithLifecycle] to enforce uniform lifecycle safety across
 * all screens in the application.
 *
 * Usage:
 * ```kotlin
 * val uiState by viewModel.uiState.collectUi()
 * ```
 */
@Composable
fun <T> StateFlow<T>.collectUi(
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
): State<T> = collectAsStateWithLifecycle(minActiveState = minActiveState)

/**
 * Alias for [collectUi] on [StateFlow].
 *
 * Usage:
 * ```kotlin
 * val uiState by viewModel.uiState.collectUiState()
 * ```
 */
@Composable
fun <T> StateFlow<T>.collectUiState(
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
): State<T> = collectAsStateWithLifecycle(minActiveState = minActiveState)

/**
 * Direct lifecycle-aware UI state collection for [BaseViewModel].
 *
 * Eliminates the need to explicitly reference `.uiState`.
 *
 * Usage:
 * ```kotlin
 * val uiState by viewModel.collectUi()
 * ```
 */
@Composable
fun <S : UiState, E : UiEvent, F : UiEffect> BaseViewModel<S, E, F>.collectUi(
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
): State<S> = uiState.collectAsStateWithLifecycle(minActiveState = minActiveState)

/**
 * Alias for [collectUi] on [BaseViewModel].
 *
 * Usage:
 * ```kotlin
 * val uiState by viewModel.collectUiState()
 * ```
 */
@Composable
fun <S : UiState, E : UiEvent, F : UiEffect> BaseViewModel<S, E, F>.collectUiState(
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
): State<S> = uiState.collectAsStateWithLifecycle(minActiveState = minActiveState)
