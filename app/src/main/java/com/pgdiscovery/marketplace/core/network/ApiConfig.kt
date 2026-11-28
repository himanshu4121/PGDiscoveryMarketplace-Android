package com.pgdiscovery.marketplace.core.network

/**
 * Central API configuration. Screens/features must not hardcode base URLs.
 *
 * Environment-specific values come from product flavors via [BuildConfig.API_BASE_URL].
 */
data class ApiConfig(
    val baseUrl: String,
    val connectTimeoutSeconds: Long = 30,
    val readTimeoutSeconds: Long = 30,
    val writeTimeoutSeconds: Long = 30,
    val enableHttpLogging: Boolean = false,
)
