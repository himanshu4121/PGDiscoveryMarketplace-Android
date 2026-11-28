package com.pgdiscovery.marketplace.core.locale

import androidx.annotation.StringRes
import com.pgdiscovery.marketplace.R
import java.util.Locale

/**
 * Supported in-app languages. Codes match `values-xx` resource folders.
 */
enum class AppLanguage(
    val code: String,
    @StringRes val displayNameRes: Int,
) {
    ENGLISH(code = "en", displayNameRes = R.string.language_english),
    GUJARATI(code = "gu", displayNameRes = R.string.language_gujarati),
    HINDI(code = "hi", displayNameRes = R.string.language_hindi),
    ;

    fun toLocale(): Locale = Locale.forLanguageTag(code)

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}
