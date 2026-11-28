package com.pgdiscovery.marketplace.core.common.result

/**
 * Application-level result type. UI and ViewModels must not see raw Retrofit/OkHttp exceptions.
 */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val error: AppError) : AppResult<Nothing>

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error

    fun getOrNull(): T? = when (this) {
        is Success -> data
        is Error -> null
    }
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Error -> this
}

inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) action(data)
    return this
}

inline fun <T> AppResult<T>.onError(action: (AppError) -> Unit): AppResult<T> {
    if (this is AppResult.Error) action(error)
    return this
}

inline fun <T, R> AppResult<T>.fold(onSuccess: (T) -> R, onError: (AppError) -> R): R = when (this) {
    is AppResult.Success -> onSuccess(data)
    is AppResult.Error -> onError(error)
}

sealed interface AppError {
    data object NoInternet : AppError
    data object Timeout : AppError
    data object Serialization : AppError
    /** HTTP 401 — session invalid; refresh or log out. */
    data class Unauthorized(val message: String? = null) : AppError
    /** HTTP 403 — authenticated but lacking permission; never log out. */
    data class Forbidden(val message: String? = null) : AppError
    data object NotFound : AppError
    data class Http(val code: Int, val message: String? = null) : AppError
    data class Unknown(val message: String? = null) : AppError
}
