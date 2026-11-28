package com.pgdiscovery.marketplace.core.network.di

import com.pgdiscovery.marketplace.core.base.api.ApiResponse
import com.pgdiscovery.marketplace.core.base.api.ApiUiState
import com.pgdiscovery.marketplace.core.base.api.RefreshTokenRequest
import com.pgdiscovery.marketplace.core.base.api.TokenData
import com.pgdiscovery.marketplace.core.common.utils.Constants
import com.pgdiscovery.marketplace.core.rbac.UserSessionManager
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
import dagger.Lazy
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator
    @Inject
    constructor(
        private val tokenApi: Lazy<TokenApi>,
        private val userSessionManager: Lazy<UserSessionManager>,
    ) : SafeApiCall,
        Authenticator {
        override fun authenticate(
            route: Route?,
            response: Response,
        ): Request? {
            // Avoid infinite retry loops when refresh itself returns 401.
            if (responseCount(response) >= 2) {
                Timber.w("TokenAuthenticator: refresh already retried — giving up")
                onAuthFailed()
                return null
            }

            return runBlocking {
                when (val result = getUpdatedToken()) {
                    is ApiUiState.Loading -> {
                        Timber.d("TokenAuthenticator: refresh still loading")
                        null
                    }

                    is ApiUiState.Success -> {
                        val accessToken = result.data.data?.accessToken
                        val refreshToken = result.data.data?.refreshToken
                        if (accessToken.isNullOrBlank()) {
                            Timber.w("TokenAuthenticator: Success but accessToken missing")
                            onAuthFailed()
                            null
                        } else {
                            SharedPrefsManager.setStr(Constants.AUTH_TOKEN, accessToken)
                            if (!refreshToken.isNullOrBlank()) {
                                SharedPrefsManager.setStr(Constants.REF_TOKEN, refreshToken)
                            }
                            response.request.newBuilder()
                                .header("Authorization", "Bearer $accessToken")
                                .build()
                        }
                    }

                    is ApiUiState.Error -> {
                        Timber.e("TokenAuthenticator: refresh failed — ${result.message}")
                        onAuthFailed()
                        null
                    }
                }
            }
        }

        private suspend fun getUpdatedToken(): ApiUiState<ApiResponse<TokenData>> {
            val refreshToken = SharedPrefsManager.getStr(Constants.REF_TOKEN)
            if (refreshToken.isNullOrBlank()) {
                Timber.w("TokenAuthenticator: no refreshToken in prefs")
                return ApiUiState.Error("Missing refresh token")
            }
            return safeApiCall {
                tokenApi.get().refreshAccessToken(RefreshTokenRequest(refreshToken))
            }
        }

        private fun onAuthFailed() {
            Timber.d("UserBlock TokenAuthenticator")
            userSessionManager.get().clear()
            SharedPrefsManager.clearAll()
            SharedPrefsManager.setBool(Constants.IS_LOGGED_IN, false)
        }

        private fun responseCount(response: Response): Int {
            var count = 1
            var prior = response.priorResponse
            while (prior != null) {
                count++
                prior = prior.priorResponse
            }
            return count
        }
    }
