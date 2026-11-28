package com.pgdiscovery.marketplace.core.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.common.result.AppError
import com.pgdiscovery.marketplace.core.common.result.AppResult
import com.pgdiscovery.marketplace.core.logging.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Base ViewModel enforcing Unidirectional Data Flow (MVI pattern):
 * - [State]: Represents the immutable screen state.
 * - [Event]: Represents user intents / actions triggered from the UI.
 * - [Effect]: Represents single-shot side effects (e.g. navigation, snackbars, toasts).
 *
 * Provides main-safe API invocation helpers, resilient HTTP error handling,
 * and background cryptographic utilities.
 */
abstract class BaseViewModel<State : UiState, Event : UiEvent, Effect : UiEffect>(
    initialState: State,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<State> = _uiState.asStateFlow()

    private val _effect = Channel<Effect>(Channel.BUFFERED)
    val effect: Flow<Effect> = _effect.receiveAsFlow()

    protected val currentState: State
        get() = _uiState.value

    /**
     * Entry point for processing user actions dispatched from the UI.
     */
    abstract fun onEvent(event: Event)

    /**
     * Atomically updates current UI state using the provided [reducer].
     */
    protected fun setState(reducer: State.() -> State) {
        _uiState.update(reducer)
    }

    /**
     * Emits a one-time side effect to be consumed by the UI.
     */
    protected fun sendEffect(effect: Effect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }


    // =========================================================================
    // Production-Grade API Invocation Helpers (Main-Safe, Zero ANR Risk)
    // =========================================================================

    /**
     * Executes an API call safely for an [LceState] flow:
     * - Dispatches initial [LceState.Loading] on the main thread.
     * - Executes [apiCall] off-thread on [dispatcher] ([Dispatchers.IO]).
     * - Handles coroutine cancellation transparently without swallowing.
     * - Safely parses HTTP/network errors off-thread to prevent UI jank.
     * - Updates flow with [LceState.Content] on success or [LceState.Error] on failure.
     */
    protected fun <T> MutableStateFlow<LceState<T>>.launchApiCall(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        apiCall: suspend () -> T,
    ): Job {
        return viewModelScope.launch {
            value = LceState.Loading
            try {
                val response = withContext(dispatcher) {
                    apiCall()
                }
                value = LceState.Content(response)
            } catch (ce: CancellationException) {
                // Never swallow cancellation in coroutines
                throw ce
            } catch (throwable: Throwable) {
                val appError = withContext(Dispatchers.IO) {
                    parseErrorToAppError(throwable)
                }
                logApiFailure(throwable, appError)
                value = LceState.Error(
                    message = appErrorToUiText(appError, throwable),
                    throwable = throwable,
                )
            }
        }
    }

    /**
     * Executes an API call in [viewModelScope] and emits results to MVI reducers.
     *
     * @param dispatcher The coroutine dispatcher for the network call (default: [Dispatchers.IO]).
     * @param onStart Optional callback when the request begins (e.g., to set loading flags).
     * @param onError Optional callback receiving parsed [AppError].
     * @param onSuccess Callback executed when the API call succeeds.
     */
    protected fun <T> launchApiCall(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        onStart: (() -> Unit)? = null,
        onError: (suspend (AppError) -> Unit)? = null,
        onSuccess: suspend (T) -> Unit,
        apiCall: suspend () -> T,
    ): Job {
        return viewModelScope.launch {
            onStart?.invoke()
            try {
                val response = withContext(dispatcher) {
                    apiCall()
                }
                onSuccess(response)
            } catch (ce: CancellationException) {
                throw ce
            } catch (throwable: Throwable) {
                val appError = withContext(Dispatchers.IO) {
                    parseErrorToAppError(throwable)
                }
                logApiFailure(throwable, appError)
                onError?.invoke(appError)
            }
        }
    }

    /**
     * Executes an API call and returns an [AppResult] encapsulating success or [AppError].
     * Safe to invoke from any coroutine context without blocking the main thread.
     */
    protected suspend fun <T> executeApiCall(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        apiCall: suspend () -> T,
    ): AppResult<T> = withContext(dispatcher) {
        try {
            AppResult.Success(apiCall())
        } catch (ce: CancellationException) {
            throw ce
        } catch (throwable: Throwable) {
            val appError = parseErrorToAppError(throwable)
            logApiFailure(throwable, appError)
            AppResult.Error(appError)
        }
    }

    /**
     * Writes a structured API failure line into the local diagnostic log file.
     */
    private fun logApiFailure(throwable: Throwable, appError: AppError) {
        val screen = AppLogger.currentScreen()
        val detail = formatAppErrorForLog(appError)
        AppLogger.api(
            "API ERROR on $screen | $detail | cause=${throwable.javaClass.simpleName}: ${throwable.message}",
            throwable,
        )
    }

    private fun formatAppErrorForLog(error: AppError): String = when (error) {
        AppError.NoInternet -> "type=NoInternet"
        AppError.Timeout -> "type=Timeout"
        AppError.Serialization -> "type=Serialization"
        AppError.NotFound -> "type=NotFound"
        is AppError.Unauthorized -> "type=Unauthorized message=${error.message.orEmpty()}"
        is AppError.Forbidden -> "type=Forbidden message=${error.message.orEmpty()}"
        is AppError.Http -> "type=Http code=${error.code} message=${error.message.orEmpty()}"
        is AppError.Unknown -> "type=Unknown message=${error.message.orEmpty()}"
    }

    /**
     * Maps an already-parsed [AppError] to [UiText] so HTTP error bodies are not read twice.
     */
    private fun appErrorToUiText(error: AppError, throwable: Throwable): UiText = when (error) {
        AppError.NoInternet -> UiText.resource(R.string.error_network)
        AppError.Timeout -> UiText.resource(R.string.error_connection_timeout)
        AppError.Serialization -> UiText.resource(R.string.error_something_went_wrong)
        AppError.NotFound -> {
            val code = (throwable as? HttpException)?.code() ?: 404
            UiText.resource(R.string.error_server_with_code, code)
        }
        is AppError.Unauthorized -> {
            val message = error.message?.takeIf { it.isNotBlank() }
            if (message != null) UiText.dynamic(message)
            else UiText.resource(
                R.string.error_server_with_code,
                (throwable as? HttpException)?.code() ?: 401,
            )
        }
        is AppError.Forbidden -> {
            val message = error.message?.takeIf { it.isNotBlank() }
            if (message != null) UiText.dynamic(message)
            else UiText.resource(R.string.error_access_denied)
        }
        is AppError.Http -> {
            val message = error.message?.takeIf { it.isNotBlank() }
            if (message != null) UiText.dynamic(message)
            else UiText.resource(R.string.error_server_with_code, error.code)
        }
        is AppError.Unknown -> {
            val message = error.message?.takeIf { it.isNotBlank() }
            if (message != null) UiText.dynamic(message)
            else UiText.resource(R.string.error_something_went_wrong)
        }
    }

    // =========================================================================
    // Error Parsing & Normalization (Thread-Safe)
    // =========================================================================

    /**
     * Maps a [Throwable] to an application-level [AppError].
     * Note: Reading [HttpException.response().errorBody()] performs I/O and must run on [Dispatchers.IO].
     */
    protected fun parseErrorToAppError(throwable: Throwable): AppError {
        return when (throwable) {
            is SocketTimeoutException -> AppError.Timeout
            is IOException -> AppError.NoInternet
            is HttpException -> {
                val (code, message) = parseHttpExceptionDetails(throwable)
                when (code) {
                    401 -> AppError.Unauthorized(message = message)
                    403 -> AppError.Forbidden(message = message)
                    404 -> AppError.NotFound
                    else -> AppError.Http(code = code, message = message)
                }
            }
            else -> AppError.Unknown(throwable.localizedMessage)
        }
    }

    /**
     * Maps a [Throwable] directly to a user-facing [UiText].
     */
    protected fun parseErrorToUiText(throwable: Throwable): UiText {
        return when (throwable) {
            is SocketTimeoutException -> UiText.resource(R.string.error_connection_timeout)
            is IOException -> UiText.resource(R.string.error_network)
            is HttpException -> {
                val (_, message) = parseHttpExceptionDetails(throwable)
                if (message != null) {
                    UiText.dynamic(message)
                } else {
                    UiText.resource(R.string.error_server_with_code, throwable.code())
                }
            }
            else -> {
                val message = throwable.localizedMessage
                if (message != null) {
                    UiText.dynamic(message)
                } else {
                    UiText.resource(R.string.error_something_went_wrong)
                }
            }
        }
    }

    /**
     * Safely parses an HTTP response error body using [sharedJson].
     * Returns a pair of HTTP status code and human-readable error message.
     */
    private fun parseHttpExceptionDetails(exception: HttpException): Pair<Int, String?> {
        val code = exception.code()
        val errorBody = try {
            exception.response()?.errorBody()?.string()
        } catch (e: Exception) {
            null
        }

        if (errorBody.isNullOrBlank()) {
            return code to exception.message()
        }

        return try {
            val jsonElement = sharedJson.parseToJsonElement(errorBody)
            when (jsonElement) {
                is JsonObject -> {
                    val message = jsonElement["message"]?.jsonPrimitive?.content
                        ?: jsonElement["msg"]?.jsonPrimitive?.content
                        ?: jsonElement["error"]?.jsonPrimitive?.content
                        ?: errorBody
                    code to message
                }
                is JsonArray -> {
                    val message = jsonElement.joinToString(", ") { it.jsonPrimitive.content }
                    code to message
                }
                is JsonPrimitive -> {
                    code to jsonElement.content
                }
            }
        } catch (e: Exception) {
            code to errorBody
        }
    }

    // =========================================================================
    // Cryptography Utilities (Offloaded to Dispatchers.Default)
    // =========================================================================

    /**
     * Decrypts AES-GCM ciphertext from hex strings.
     * Guaranteed to execute on [Dispatchers.Default] so the main thread is never blocked.
     *
     * @param encryptedHex Hex-encoded ciphertext.
     * @param ivHex Hex-encoded initialization vector.
     * @param tagHex Hex-encoded GCM authentication tag.
     * @param keyHex Hex-encoded secret key.
     * @return Decrypted UTF-8 string, or null on decryption failure.
     */
    suspend fun decryptAesGcm(
        encryptedHex: String,
        ivHex: String,
        tagHex: String,
        keyHex: String,
    ): String? = withContext(Dispatchers.Default) {
        decryptAesGcmInternal(encryptedHex, ivHex, tagHex, keyHex)
    }

    /**
     * Encrypts plaintext using AES/CTR.
     * Guaranteed to execute on [Dispatchers.Default] so the main thread is never blocked.
     *
     * @param value Plaintext to encrypt.
     * @param key Secret key string.
     * @param iv Initialization vector string.
     * @return Hex-encoded ciphertext.
     */
    @Throws(GeneralSecurityException::class)
    suspend fun encryptAesCtr(
        value: String,
        key: String,
        iv: String,
    ): String = withContext(Dispatchers.Default) {
        encryptAesCtrInternal(value, key, iv)
    }

    companion object {
        /**
         * Reusable Json instance configured for lenient error response parsing.
         */
        private val sharedJson: Json by lazy {
            Json {
                ignoreUnknownKeys = true
                isLenient = true
                coerceInputValues = true
            }
        }

        /**
         * Internal AES-GCM decryption implementation.
         */
        fun decryptAesGcmInternal(
            encryptedHex: String,
            ivHex: String,
            tagHex: String,
            keyHex: String,
        ): String? {
            return try {
                val encryptedData = hexStringToByteArray(encryptedHex)
                val ivData = hexStringToByteArray(ivHex)
                val tagData = hexStringToByteArray(tagHex)
                val keyData = hexStringToByteArray(keyHex)

                val finalData = encryptedData + tagData
                val secretKey = SecretKeySpec(keyData, "AES")
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")

                val spec = GCMParameterSpec(128, ivData) // 128-bit authentication tag
                cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)

                val decryptedBytes = cipher.doFinal(finalData)
                String(decryptedBytes, Charsets.UTF_8)
            } catch (e: Exception) {
                AppLogger.err("AES-GCM decryption failed", e)
                null
            }
        }

        /**
         * Internal AES-CTR encryption implementation.
         */
        @Throws(GeneralSecurityException::class)
        fun encryptAesCtrInternal(
            value: String,
            key: String,
            iv: String,
        ): String {
            val sks = SecretKeySpec(key.toByteArray(Charsets.UTF_8), "AES")
            val cipher = Cipher.getInstance("AES/CTR/NoPadding")
            cipher.init(
                Cipher.ENCRYPT_MODE,
                sks,
                IvParameterSpec(iv.toByteArray(Charsets.UTF_8)),
            )
            val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
            return byteArrayToHexString(encrypted)
        }

        /**
         * Efficient hexadecimal string to byte array conversion.
         */
        fun hexStringToByteArray(hex: String): ByteArray {
            val cleanHex = hex.replace(" ", "").trim()
            val length = cleanHex.length
            val data = ByteArray(length / 2)
            var i = 0
            while (i < length) {
                val high = Character.digit(cleanHex[i], 16)
                val low = Character.digit(cleanHex[i + 1], 16)
                data[i / 2] = ((high shl 4) + low).toByte()
                i += 2
            }
            return data
        }

        /**
         * Converts byte array to uppercase hexadecimal string.
         */
        fun byteArrayToHexString(bytes: ByteArray): String {
            val hexChars = "0123456789ABCDEF"
            val result = CharArray(bytes.size * 2)
            for (i in bytes.indices) {
                val byteValue = bytes[i].toInt() and 0xFF
                result[i * 2] = hexChars[byteValue ushr 4]
                result[i * 2 + 1] = hexChars[byteValue and 0x0F]
            }
            return String(result)
        }
    }
}

