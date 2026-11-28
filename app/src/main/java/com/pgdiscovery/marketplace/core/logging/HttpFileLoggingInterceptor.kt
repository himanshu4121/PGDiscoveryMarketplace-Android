package com.pgdiscovery.marketplace.core.logging

import okhttp3.Interceptor
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Logs HTTP method/path/status/duration to the file logger without secrets.
 * Successful responses stay INFO; HTTP errors and network failures are ERROR.
 */
@Singleton
class HttpFileLoggingInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val method = request.method
        val url = request.url
        val host = url.host
        val isS3 = host.contains("amazonaws.com", ignoreCase = true) ||
            host.contains("s3.", ignoreCase = true)

        val pathForLog = if (isS3) {
            "s3://$host${url.encodedPath}"
        } else {
            buildString {
                append(url.encodedPath)
                if (url.querySize > 0) {
                    append('?')
                    append(sanitizeQuery(url))
                }
            }
        }

        val started = System.nanoTime()
        return try {
            val response = chain.proceed(request)
            val tookMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)
            val code = response.code
            if (code in 200..299) {
                AppLogger.api("$method $pathForLog -> $code (${tookMs}ms)")
            } else {
                val apiMessage = peekErrorMessage(response)
                val detail = buildString {
                    append("$method $pathForLog -> ERROR $code (${tookMs}ms)")
                    if (!apiMessage.isNullOrBlank()) {
                        append(" message=")
                        append(apiMessage)
                    }
                }
                AppLogger.api(detail, HttpStatusException(code, apiMessage))
            }
            response
        } catch (e: IOException) {
            val tookMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)
            AppLogger.api(
                "$method $pathForLog -> NETWORK_FAILED (${tookMs}ms) cause=${e.javaClass.simpleName}: ${e.message}",
                e,
            )
            throw e
        }
    }

    /**
     * Peeks a small slice of the error body so Retrofit can still read it.
     */
    private fun peekErrorMessage(response: Response): String? {
        return runCatching {
            val peeked = response.peekBody(MAX_PEEK_BYTES)
            val raw = peeked.string().trim()
            if (raw.isEmpty()) return null
            val fromJson = runCatching {
                val json = JSONObject(raw)
                sequenceOf("message", "msg", "error")
                    .mapNotNull { key -> json.optString(key).takeIf { it.isNotBlank() } }
                    .firstOrNull()
            }.getOrNull()
            (fromJson ?: raw).replace('\n', ' ').take(MAX_MESSAGE_CHARS)
        }.getOrNull()
    }

    private fun sanitizeQuery(url: okhttp3.HttpUrl): String {
        val parts = mutableListOf<String>()
        for (i in 0 until url.querySize) {
            val name = url.queryParameterName(i)
            val value = if (SENSITIVE_QUERY_KEYS.any { it.equals(name, ignoreCase = true) }) {
                "***"
            } else {
                url.queryParameterValue(i).orEmpty()
            }
            parts += "$name=$value"
        }
        return parts.joinToString("&")
    }

    /** Lightweight marker so Timber records HTTP status failures as ERROR with a throwable. */
    class HttpStatusException(
        val code: Int,
        val apiMessage: String?,
    ) : RuntimeException(
        buildString {
            append("HTTP ")
            append(code)
            if (!apiMessage.isNullOrBlank()) {
                append(": ")
                append(apiMessage)
            }
        },
    )

    companion object {
        private const val MAX_PEEK_BYTES = 8_192L
        private const val MAX_MESSAGE_CHARS = 500
        private val SENSITIVE_QUERY_KEYS = setOf(
            "token",
            "access_token",
            "refresh_token",
            "password",
            "X-Amz-Signature",
            "X-Amz-Credential",
            "X-Amz-Security-Token",
        )
    }
}
