package com.pgdiscovery.marketplace.core.rbac

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import java.text.NumberFormat
import java.util.Locale

val LocalUserSession = compositionLocalOf<UserSession?> { null }

enum class PriceType {
    SALES_ORDER,
    PROJECT,
    PRODUCT_SELLING,
    PRODUCT_PURCHASE,
}

@Composable
fun rememberUserSession(manager: UserSessionManager): UserSession? {
    val session by manager.session.collectAsState()
    return session
}

@Composable
fun PermissionGuard(
    permission: String,
    session: UserSession? = LocalUserSession.current,
    fallback: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    if (session?.has(permission) == true) {
        content()
    } else {
        fallback()
    }
}

@Composable
fun PermissionGuard(
    allowed: Boolean,
    fallback: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    if (allowed) {
        content()
    } else {
        fallback()
    }
}

/**
 * Renders [content] when [RbacNavPolicy.canAccessKey] allows [key]; otherwise [AccessDeniedContent].
 */
@Composable
fun RbacGuardedContent(
    key: Any?,
    onGoBack: () -> Unit,
    session: UserSession? = LocalUserSession.current,
    content: @Composable () -> Unit,
) {
    if (RbacNavPolicy.canAccessKey(session, key)) {
        content()
    } else {
        AccessDeniedContent(onGoBack = onGoBack)
    }
}

private fun formatCurrency(amount: Long): String =
    NumberFormat.getNumberInstance(Locale("en", "IN")).format(amount)

@Composable
fun PriceText(
    amount: Double?,
    type: PriceType,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    session: UserSession? = LocalUserSession.current,
    maskedPlaceholder: String = "••••••",
    emptyPlaceholder: String = "—",
) {
    // Foundation: no price-visibility gating — show when session is present.
    @Suppress("UNUSED_PARAMETER")
    val unusedType = type
    @Suppress("UNUSED_PARAMETER")
    val unusedMasked = maskedPlaceholder

    if (amount == null || session == null) {
        Text(emptyPlaceholder, modifier = modifier, style = style)
        return
    }

    Text(
        text = "₹${formatCurrency(amount.toLong())}",
        modifier = modifier,
        style = style,
    )
}

/** Formats a currency string or returns empty placeholder when session is absent. */
fun maskPriceIfNeeded(
    session: UserSession?,
    type: PriceType,
    formattedAmount: String?,
    maskedPlaceholder: String = "••••••",
): String {
    @Suppress("UNUSED_PARAMETER")
    val unusedType = type
    @Suppress("UNUSED_PARAMETER")
    val unusedMasked = maskedPlaceholder

    if (formattedAmount.isNullOrBlank()) return "—"
    // Foundation: always allow viewing when a session exists.
    return if (session != null) formattedAmount else "—"
}
