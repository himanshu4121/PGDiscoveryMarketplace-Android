package com.pgdiscovery.marketplace.core.logging

import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Redacts secrets and obvious PII before writing to log files or Crashlytics.
 */
@Singleton
class LogSanitizer @Inject constructor() {

    fun sanitize(input: String?): String {
        if (input.isNullOrEmpty()) return ""
        var result: String = input
        SENSITIVE_PATTERNS.forEach { (pattern, replacement) ->
            result = pattern.matcher(result).replaceAll(replacement)
        }
        return result
    }

    companion object {
        private val SENSITIVE_PATTERNS: List<Pair<Pattern, String>> = listOf(
            Pattern.compile(
                "(?i)(authorization\\s*[:=]\\s*Bearer\\s+)\\S+",
            ) to "$1***",
            Pattern.compile(
                "(?i)(\"?accessToken\"?\\s*[:=]\\s*\"?)[^,\"\\s}]+",
            ) to "$1***",
            Pattern.compile(
                "(?i)(\"?refreshToken\"?\\s*[:=]\\s*\"?)[^,\"\\s}]+",
            ) to "$1***",
            Pattern.compile(
                "(?i)(\"?password\"?\\s*[:=]\\s*\"?)[^,\"\\s}]+",
            ) to "$1***",
            Pattern.compile(
                "(?i)(\"?fcmToken\"?\\s*[:=]\\s*\"?)[^,\"\\s}]+",
            ) to "$1***",
            Pattern.compile(
                "(?i)(cookie\\s*[:=]\\s*)[^\\r\\n]+",
            ) to "$1***",
            Pattern.compile(
                "\\b[A-Z]{5}[0-9]{4}[A-Z]\\b",
            ) to "***PAN***",
            Pattern.compile(
                "\\b[2-9][0-9]{11}\\b",
            ) to "***AADHAAR***",
        )
    }
}
