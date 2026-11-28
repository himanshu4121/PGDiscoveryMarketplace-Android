package com.pgdiscovery.marketplace.feature.auth

import com.pgdiscovery.marketplace.core.common.utils.Constants
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local-only auth session for the static (no-API) Owner build.
 * Persists login flag via [SharedPrefsManager]; no tokens or network.
 */
object StaticAuthSession {

    private const val KEY_OWNER_NAME = "STATIC_OWNER_NAME"
    private const val KEY_OWNER_EMAIL = "STATIC_OWNER_EMAIL"

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    fun refresh() {
        _isLoggedIn.value = SharedPrefsManager.getBool(Constants.IS_LOGGED_IN)
    }

    fun signIn(name: String, email: String) {
        SharedPrefsManager.setStr(KEY_OWNER_NAME, name)
        SharedPrefsManager.setStr(KEY_OWNER_EMAIL, email)
        SharedPrefsManager.setBool(Constants.IS_LOGGED_IN, true)
        _isLoggedIn.value = true
    }

    fun signOut() {
        SharedPrefsManager.setBool(Constants.IS_LOGGED_IN, false)
        SharedPrefsManager.setStr(KEY_OWNER_NAME, null)
        SharedPrefsManager.setStr(KEY_OWNER_EMAIL, null)
        _isLoggedIn.value = false
    }

    fun ownerName(): String =
        SharedPrefsManager.getStr(KEY_OWNER_NAME).orEmpty().ifBlank { "PG Owner" }

    fun ownerEmail(): String =
        SharedPrefsManager.getStr(KEY_OWNER_EMAIL).orEmpty()
}
