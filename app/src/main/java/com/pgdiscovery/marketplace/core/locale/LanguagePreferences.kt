package com.pgdiscovery.marketplace.core.locale

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the user-selected [AppLanguage] in SharedPreferences so it survives process death.
 */
@Singleton
class LanguagePreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getLanguage(): AppLanguage = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null))

    fun setLanguage(language: AppLanguage) {
        prefs.edit { putString(KEY_LANGUAGE, language.code) }
    }

    companion object {
        private const val PREFS_NAME = "pg_discovery_marketplace_pref"
        private const val KEY_LANGUAGE = "selected_language"

        /**
         * Static read for [android.app.Activity.attachBaseContext] before Hilt is available.
         *
         * Must use [context] directly — do **not** call [Context.getApplicationContext] here.
         * During early attach, `applicationContext` can still be null.
         */
        fun read(context: Context): AppLanguage =
            AppLanguage.fromCode(
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getString(KEY_LANGUAGE, null),
            )

        fun write(context: Context, language: AppLanguage) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit { putString(KEY_LANGUAGE, language.code) }
        }
    }
}
