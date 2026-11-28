package com.pgdiscovery.marketplace.core.common.result

/**
 * Shared helpers so feature ViewModels treat 401 and 403 distinctly without duplication.
 */
fun AppError.apiMessageOrNull(): String? = when (this) {
    is AppError.Http -> message
    is AppError.Unknown -> message
    is AppError.Unauthorized -> message
    is AppError.Forbidden -> message
    else -> null
}
