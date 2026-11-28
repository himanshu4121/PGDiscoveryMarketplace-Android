package com.pgdiscovery.marketplace.core.common.model

/**
 * Shared API sort direction values for list endpoints (`sortOrder` query param).
 */
enum class SortOrder(val apiValue: String) {
    ASC("asc"),
    DESC("desc"),
}
