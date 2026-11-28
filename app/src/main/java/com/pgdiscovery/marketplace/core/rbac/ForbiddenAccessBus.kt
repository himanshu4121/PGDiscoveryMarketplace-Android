package com.pgdiscovery.marketplace.core.rbac

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * One-off bus for 403 Access Denied UX. Never triggers logout.
 */
@Singleton
class ForbiddenAccessBus @Inject constructor() {

    private val _events = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events: SharedFlow<Unit> = _events.asSharedFlow()

    fun emitAccessDenied() {
        _events.tryEmit(Unit)
    }
}
