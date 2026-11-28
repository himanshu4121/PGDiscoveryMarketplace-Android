package com.pgdiscovery.marketplace.core.base

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource

/**
 * Marker interface for all UI State models.
 * State must be immutable, representable as a data class or sealed hierarchy.
 */
@Immutable
interface UiState

/**
 * Marker interface for all UI Events (user intents / actions) dispatched from UI to ViewModel.
 */
interface UiEvent

/**
 * Marker interface for one-off Side Effects (navigation, snackbar, toast) emitted by ViewModel to UI.
 */
interface UiEffect

/**
 * Represents a text that can either be a hardcoded string or an Android string resource.
 * Enables ViewModels to remain decoupled from Android [Context].
 */
@Immutable
sealed interface UiText {
    data class DynamicString(val value: String) : UiText
    data class StringResource(@StringRes val resId: Int, val args: List<Any> = emptyList()) : UiText

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is StringResource -> stringResource(resId, *args.toTypedArray())
    }

    fun asString(context: Context): String = when (this) {
        is DynamicString -> value
        is StringResource -> context.getString(resId, *args.toTypedArray())
    }

    companion object {
        fun dynamic(value: String): UiText = DynamicString(value)
        fun resource(@StringRes resId: Int, vararg args: Any): UiText =
            StringResource(resId, args.toList())
    }
}

/**
 * Standard Loading-Content-Error wrapper for data-driven screens.
 */
@Immutable
sealed interface LceState<out T> {
    data object Loading : LceState<Nothing>
    data class Content<T>(val data: T) : LceState<T>
    data class Error(val message: UiText, val throwable: Throwable? = null) : LceState<Nothing>
}
