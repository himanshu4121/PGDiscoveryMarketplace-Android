package com.pgdiscovery.marketplace.core.logging

import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

/**
 * One UUID per process start plus a monotonic sequence for ordered log lines.
 */
@Singleton
class LogSession @Inject constructor() {
    val sessionId: String = UUID.randomUUID().toString().take(8)

    private val sequence = AtomicLong(0L)

    fun nextSeq(): Long = sequence.incrementAndGet()
}
