package com.pgdiscovery.marketplace.core.locale

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Global in-app locale source of truth.
 *
 * Persists via [LanguagePreferences] and exposes the active [AppLanguage] so the Activity
 * can wrap Compose with an updated [android.content.res.Configuration] without a full
 * process/activity restart that would replay splash.
 */
@Singleton
class AppLocaleController @Inject constructor(
    private val languagePreferences: LanguagePreferences,
) {
    private val _language = MutableStateFlow(languagePreferences.getLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun current(): AppLanguage = _language.value

    fun setLanguage(language: AppLanguage) {
        if (language == _language.value) return
        languagePreferences.setLanguage(language)
        _language.value = language
    }
}
