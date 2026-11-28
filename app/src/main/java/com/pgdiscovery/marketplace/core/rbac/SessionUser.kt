package com.pgdiscovery.marketplace.core.rbac

import kotlinx.serialization.Serializable

/** Persisted authenticated user profile used by SharedPrefs + RBAC session restore. */
@Serializable
data class SessionUser(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null,
    val mobileNumber: String? = null,
    val designation: String? = null,
    val status: String? = null,
    val roles: List<String>? = null,
    val permissions: List<String>? = null,
)

fun SessionUser.toUserSession(): UserSession = UserSession(
    id = id.orEmpty(),
    name = name.orEmpty(),
    email = email,
    mobileNumber = mobileNumber,
    designation = designation,
    status = status,
    roles = roles.orEmpty(),
    permissions = permissions.orEmpty().filter { it.isNotBlank() }.toSet(),
)
