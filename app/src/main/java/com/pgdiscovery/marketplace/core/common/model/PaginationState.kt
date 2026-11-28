package com.pgdiscovery.marketplace.core.common.model

import androidx.compose.runtime.Immutable

/**
 * Reusable client-side pagination tracker for paged list APIs that return [PageMeta].
 *
 * Use [resetToFirstPage] whenever search/filters change, then [applyMeta] after each response.
 * Call [nextPage] only when [canLoadMore] is true.
 */
@Immutable
data class PaginationState(
    val page: Int = 1,
    val limit: Int = DEFAULT_LIMIT,
    val total: Int = 0,
    val totalPages: Int = 0,
    val isLoadingMore: Boolean = false,
) {
    val endReached: Boolean
        get() = if (totalPages > 0) page >= totalPages else (total > 0 && page * limit >= total)

    val canLoadMore: Boolean
        get() = !isLoadingMore && !endReached && (totalPages > 0 || (total > 0 && total > page * limit))

    fun resetToFirstPage(limit: Int = this.limit): PaginationState = copy(
        page = 1,
        limit = limit.coerceIn(1, MAX_LIMIT),
        total = 0,
        totalPages = 0,
        isLoadingMore = false,
    )

    fun applyMeta(meta: PageMeta): PaginationState {
        val effectiveLimit = meta.limit.coerceIn(1, MAX_LIMIT)
        val computedTotalPages = when {
            meta.totalPages > 0 -> meta.totalPages
            meta.total > 0 -> ((meta.total + effectiveLimit - 1) / effectiveLimit).coerceAtLeast(1)
            else -> 0
        }
        return copy(
            page = meta.page.coerceAtLeast(1),
            limit = effectiveLimit,
            total = meta.total.coerceAtLeast(0),
            totalPages = computedTotalPages,
            isLoadingMore = false,
        )
    }

    fun nextPage(): Int = page + 1

    companion object {
        const val DEFAULT_LIMIT = 10
        const val MAX_LIMIT = 100
    }
}
