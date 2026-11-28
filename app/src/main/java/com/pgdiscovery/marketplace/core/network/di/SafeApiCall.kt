package com.pgdiscovery.marketplace.core.network.di

import com.pgdiscovery.marketplace.core.base.api.ApiUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * Safe API wrapper that maps every call into [ApiUiState]: Loading → Success | Error.
 */
interface SafeApiCall {
    suspend fun <T> safeApiCall(apiCall: suspend () -> T): ApiUiState<T> =
        withContext(Dispatchers.IO) {
            try {
                ApiUiState.Success(apiCall.invoke())
            } catch (e: Exception) {
                Timber.e(e, "safeApiCall failed")
                ApiUiState.Error(e.localizedMessage ?: "Error in SafeApiCall")
            }
        }
}
