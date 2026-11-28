package com.pgdiscovery.marketplace.core.locale

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import java.util.Locale

/**
 * Applies [AppLanguage] to a [Context] / [Configuration] so string resources and layout
 * direction follow the user selection for the entire app.
 */
object LocaleManager {

    fun wrap(context: Context): Context =
        wrap(context, LanguagePreferences.read(context))

    fun wrap(context: Context, language: AppLanguage): Context {
        val locale = language.toLocale()
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        applyLocale(config, locale)
        return context.createConfigurationContext(config)
    }

    fun updateConfiguration(baseConfig: Configuration, language: AppLanguage): Configuration {
        val locale = language.toLocale()
        Locale.setDefault(locale)
        return Configuration(baseConfig).also { applyLocale(it, locale) }
    }

    /**
     * Mutates [context] resources to the stored (or provided) language.
     * Used from [android.app.Activity.onConfigurationChanged] so orientation / uiMode
     * updates do not wipe the in-app locale.
     */
    @Suppress("DEPRECATION")
    fun applyToResources(context: Context, language: AppLanguage = LanguagePreferences.read(context)) {
        val locale = language.toLocale()
        Locale.setDefault(locale)
        val resources = context.resources
        val config = updateConfiguration(resources.configuration, language)
        resources.updateConfiguration(config, resources.displayMetrics)
    }

    private fun applyLocale(config: Configuration, locale: Locale) {
        config.setLocales(LocaleList(locale))
        config.setLocale(locale)
    }
}
