package com.pgdiscovery.marketplace.core.base.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    @SerialName("data")
    val data: T? = null,
    @SerialName("success")
    val success: Boolean? = null,
    @SerialName("status")
    val status: Int? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("method")
    val method: String? = null,
)
