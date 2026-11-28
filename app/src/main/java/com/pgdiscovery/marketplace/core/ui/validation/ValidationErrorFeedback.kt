package com.pgdiscovery.marketplace.core.ui.validation

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.offset
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.roundToInt

/**
 * Optional epoch that parent screens can bump on each submit/validation attempt
 * so fields already in an error state still replay attention feedback.
 *
 * Default `0` means only `isError` / message transitions drive feedback.
 */
val LocalValidationAttempt = compositionLocalOf { 0 }

private val hapticMutex = Mutex()
@Volatile
private var lastHapticUptimeMs: Long = 0L
private const val HapticDebounceMs = 120L

/**
 * Subtle horizontal attention shake used when a field enters (or re-signals)
 * a validation error state. Also triggers a light haptic, debounced so multiple
 * fields erroring on the same submit only vibrate once.
 */
@Composable
fun Modifier.validationErrorAttention(
    isError: Boolean,
    errorKey: Any? = null,
): Modifier {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val attempt = LocalValidationAttempt.current
    val offsetX = remember { Animatable(0f) }
    val shakeAmplitudePx = with(density) { 6.dp.toPx() }

    LaunchedEffect(isError, errorKey, attempt) {
        if (!isError) {
            offsetX.snapTo(0f)
            return@LaunchedEffect
        }

        performDebouncedRejectHaptic(haptic)

        val pattern = floatArrayOf(
            0f,
            shakeAmplitudePx,
            -shakeAmplitudePx,
            shakeAmplitudePx * 0.65f,
            -shakeAmplitudePx * 0.65f,
            shakeAmplitudePx * 0.3f,
            0f,
        )
        for (target in pattern) {
            offsetX.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = 36),
            )
        }
    }

    return this.offset { IntOffset(offsetX.value.roundToInt(), 0) }
}

private suspend fun performDebouncedRejectHaptic(haptic: HapticFeedback) {
    hapticMutex.withLock {
        val now = SystemClock.uptimeMillis()
        if (now - lastHapticUptimeMs < HapticDebounceMs) return
        lastHapticUptimeMs = now
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
}
