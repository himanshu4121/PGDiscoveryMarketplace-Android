package com.pgdiscovery.marketplace.core.base.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MetaResponse(
    @SerialName("status")
    val status: Int? = null,
    @SerialName("message")
    val message: String? = null,
)

@Serializable
data class BaseResponse(
    @SerialName("success")
    val success: Boolean? = null,
    @SerialName("status")
    val status: Int? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("method")
    val method: String? = null,
)

@Serializable
data class BaseError(
    @SerialName("path")
    val path: String? = null,
    @SerialName("code")
    val code: Int? = null,
    @SerialName("message")
    val message: String? = null,
)
