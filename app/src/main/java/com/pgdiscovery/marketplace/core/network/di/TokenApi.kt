package com.pgdiscovery.marketplace.core.network.di

import com.pgdiscovery.marketplace.core.base.api.ApiResponse
import com.pgdiscovery.marketplace.core.base.api.RefreshTokenRequest
import com.pgdiscovery.marketplace.core.base.api.TokenData
import com.pgdiscovery.marketplace.core.common.utils.Constants
import retrofit2.http.Body
import retrofit2.http.POST

interface TokenApi {
    @POST(Constants.REFRESH_TOKEN)
    suspend fun refreshAccessToken(
        @Body body: RefreshTokenRequest,
    ): ApiResponse<TokenData>
}
