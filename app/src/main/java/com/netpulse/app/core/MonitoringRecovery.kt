package com.netpulse.app.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.retryWhen
import java.io.IOException

private const val RETRY_DELAY_MS = 5_000L

/** Recover from disk errors and platform runtime failures, never from cancellation or fatal errors. */
internal suspend fun recoverMonitoringFailure(
    onFailure: (Throwable) -> Unit,
    operation: suspend () -> Unit
): Boolean = try {
    operation()
    true
} catch (error: CancellationException) {
    throw error
} catch (error: IOException) {
    onFailure(error)
    false
} catch (error: RuntimeException) {
    onFailure(error)
    false
}

internal fun <T> Flow<T>.retryMonitoringFailures(onFailure: (Throwable) -> Unit): Flow<T> =
    retryWhen { cause, _ ->
        if (cause is CancellationException || (cause !is IOException && cause !is RuntimeException)) {
            return@retryWhen false
        }
        onFailure(cause)
        delay(RETRY_DELAY_MS)
        true
    }
