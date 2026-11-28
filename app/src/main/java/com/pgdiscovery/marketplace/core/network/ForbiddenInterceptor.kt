package com.pgdiscovery.marketplace.core.network

import com.pgdiscovery.marketplace.core.rbac.ForbiddenAccessBus
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Observes HTTP 403 responses and emits a global Access Denied event.
 * Does not modify the response or trigger logout.
 */
@Singleton
class ForbiddenInterceptor @Inject constructor(
    private val forbiddenAccessBus: ForbiddenAccessBus,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.code == 403) {
            forbiddenAccessBus.emitAccessDenied()
        }
        return response
    }
}
