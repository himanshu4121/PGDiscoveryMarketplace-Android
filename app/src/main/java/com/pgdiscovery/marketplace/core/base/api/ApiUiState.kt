package com.pgdiscovery.marketplace.core.base.api

/**
 * Network/API call result wrapper with three states: Loading, Success, Error.
 *
 * Distinct from [com.pgdiscovery.marketplace.core.base.UiState] (MVI screen-state marker).
 * Use this from repositories / [com.pgdiscovery.marketplace.core.network.di.SafeApiCall].
 */
sealed interface ApiUiState<out T> {
    data object Loading : ApiUiState<Nothing>
    data class Success<T>(val data: T) : ApiUiState<T>
    data class Error(val message: String) : ApiUiState<Nothing>
}
