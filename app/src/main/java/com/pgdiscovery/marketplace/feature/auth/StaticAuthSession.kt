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
    private const val KEY_OWNER_PHONE = "STATIC_OWNER_PHONE"

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    fun refresh() {
        _isLoggedIn.value = SharedPrefsManager.getBool(Constants.IS_LOGGED_IN)
    }

    fun signIn(name: String, email: String, phone: String = DEMO_OWNER_PHONE) {
        SharedPrefsManager.setStr(KEY_OWNER_NAME, name)
        SharedPrefsManager.setStr(KEY_OWNER_EMAIL, email)
        SharedPrefsManager.setStr(KEY_OWNER_PHONE, phone)
        SharedPrefsManager.setBool(Constants.IS_LOGGED_IN, true)
        _isLoggedIn.value = true
    }

    fun updateProfile(name: String, phone: String) {
        SharedPrefsManager.setStr(KEY_OWNER_NAME, name)
        SharedPrefsManager.setStr(KEY_OWNER_PHONE, phone)
    }

    fun signOut() {
        SharedPrefsManager.setBool(Constants.IS_LOGGED_IN, false)
        SharedPrefsManager.setStr(KEY_OWNER_NAME, null)
        SharedPrefsManager.setStr(KEY_OWNER_EMAIL, null)
        SharedPrefsManager.setStr(KEY_OWNER_PHONE, null)
        _isLoggedIn.value = false
    }

    fun ownerName(): String =
        SharedPrefsManager.getStr(KEY_OWNER_NAME).orEmpty().ifBlank { "PG Owner" }

    fun ownerEmail(): String =
        SharedPrefsManager.getStr(KEY_OWNER_EMAIL).orEmpty()

    fun ownerPhone(): String =
        SharedPrefsManager.getStr(KEY_OWNER_PHONE).orEmpty().ifBlank { DEMO_OWNER_PHONE }

    const val DEMO_OWNER_PHONE = "9898765432"
    const val DEMO_MEMBER_SINCE = "November 2023"
}
