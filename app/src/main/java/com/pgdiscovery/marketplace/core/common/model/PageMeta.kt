package com.pgdiscovery.marketplace.core.common.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Standard pagination metadata returned inside paginated `data` payloads.
 */
@Serializable
data class PageMeta(
    @SerialName("page")
    @SerializedName("page", alternate = ["currentPage"])
    val page: Int = 1,

    @SerialName("limit")
    @SerializedName("limit", alternate = ["pageSize", "perPage", "per_page"])
    val limit: Int = 20,

    @SerialName("total")
    @SerializedName("total", alternate = ["totalItems", "totalCount", "count"])
    val total: Int = 0,

    @SerialName("totalPages")
    @SerializedName("totalPages", alternate = ["total_pages", "pages", "pageCount"])
    val totalPages: Int = 0,
)
