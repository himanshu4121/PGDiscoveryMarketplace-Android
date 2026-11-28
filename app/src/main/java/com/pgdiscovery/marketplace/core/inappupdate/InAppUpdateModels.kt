package com.pgdiscovery.marketplace.core.inappupdate

/**
 * Internal phase tracking for Google Play in-app updates.
 * All user-facing update UI is owned by the Play system (consent dialog,
 * immediate full-screen flow, and completeUpdate restart screen).
 */
enum class InAppUpdatePhase {
    Idle,
    Downloading,
    Downloaded,
    Installing,
    Failed,
    Cancelled,
}

enum class InAppUpdateType {
    Flexible,
    Immediate,
}

internal object InAppUpdatePolicy {
    /**
     * Play Developer API `inAppUpdatePriority` of 4 or 5 is treated as a blocking immediate update.
     * Lower priorities use the flexible flow when Play allows it.
     */
    const val IMMEDIATE_PRIORITY_THRESHOLD = 4
}

internal fun selectPlayUpdateType(
    updatePriority: Int,
    isImmediateAllowed: Boolean,
    isFlexibleAllowed: Boolean,
): InAppUpdateType? = when {
    updatePriority >= InAppUpdatePolicy.IMMEDIATE_PRIORITY_THRESHOLD && isImmediateAllowed ->
        InAppUpdateType.Immediate
    isFlexibleAllowed -> InAppUpdateType.Flexible
    isImmediateAllowed -> InAppUpdateType.Immediate
    else -> null
}
