package com.pgdiscovery.marketplace.core.rbac

/**
 * In-memory snapshot of the authenticated user's effective RBAC state.
 * Fail-closed: [has] returns false when [permissions] is empty or the code is absent.
 */
data class UserSession(
    val id: String,
    val name: String,
    val email: String? = null,
    val mobileNumber: String? = null,
    val designation: String? = null,
    val status: String? = null,
    val roles: List<String> = emptyList(),
    val permissions: Set<String> = emptySet(),
) {
    fun has(permission: String): Boolean =
        permission.isNotBlank() && permissions.contains(permission)

    /** True when the user has [view] or the matching [manage] (manage implies view). */
    fun canAccess(view: String, manage: String): Boolean =
        has(view) || has(manage)

    val canViewDashboard: Boolean get() = has(PermissionCodes.DASHBOARD_VIEW)
}
