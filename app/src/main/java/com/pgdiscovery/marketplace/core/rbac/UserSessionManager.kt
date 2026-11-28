package com.pgdiscovery.marketplace.core.rbac

import com.pgdiscovery.marketplace.core.common.utils.Constants
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Singleton source of truth for the logged-in user's RBAC session.
 * Mirrors [SharedPrefsManager] so cold starts restore permissions before network hydration.
 */
@Singleton
class UserSessionManager @Inject constructor() {

    private val _session = MutableStateFlow<UserSession?>(null)
    val session: StateFlow<UserSession?> = _session.asStateFlow()

    val current: UserSession?
        get() = _session.value

    fun has(permission: String): Boolean = current?.has(permission) == true

    /** Restores session from encrypted prefs (call after [SharedPrefsManager.init]). */
    fun restoreFromPrefs() {
        val user = SharedPrefsManager.get<SessionUser>(Constants.CURRENT_USER) ?: run {
            _session.value = null
            return
        }
        _session.value = user.toUserSession()
    }

    fun updateFromUser(user: SessionUser) {
        SharedPrefsManager.put(user, Constants.CURRENT_USER)
        user.name?.takeIf { it.isNotBlank() }?.let {
            SharedPrefsManager.setStr(Constants.USER_NAME, it)
        }
        _session.value = user.toUserSession()
    }

    fun updatePermissions(roles: List<String>, permissions: List<String>) {
        val existing = SharedPrefsManager.get<SessionUser>(Constants.CURRENT_USER)
        val merged = (existing ?: SessionUser()).copy(
            roles = roles,
            permissions = permissions,
        )
        updateFromUser(merged)
    }

    fun clear() {
        _session.value = null
    }
}
