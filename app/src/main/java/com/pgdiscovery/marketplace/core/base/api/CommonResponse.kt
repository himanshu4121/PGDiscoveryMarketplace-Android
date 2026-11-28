package com.pgdiscovery.marketplace.core.base.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CommonResponse(
    @SerialName("detail")
    val detail: String? = null,
)
