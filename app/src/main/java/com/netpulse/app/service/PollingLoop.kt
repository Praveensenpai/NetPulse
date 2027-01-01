package com.netpulse.app.service

import com.netpulse.app.core.recoverMonitoringFailure
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.update

/** One collector owns the worker; collectLatest cancels and joins before restarting it. */
internal class PollingLoop(
    private val refreshMs: Long,
    private val onFailure: (Throwable) -> Unit
) {
    private data class State(val active: Boolean = false, val generation: Long = 0L)
    private val state = MutableStateFlow(State())

    fun setActive(value: Boolean) {
        state.update { it.copy(active = value) }
    }

    fun stop() {
        state.update { State(generation = it.generation + 1L) }
    }

    suspend fun run(onResume: suspend (reset: Boolean) -> Unit, tick: suspend () -> Unit) {
        var previousGeneration = 0L
        state.collectLatest { request ->
            if (!request.active) return@collectLatest
            recoverMonitoringFailure(onFailure) {
                onResume(request.generation != previousGeneration)
                previousGeneration = request.generation
            }
            while (currentCoroutineContext().isActive) {
                val ok = recoverMonitoringFailure(onFailure, tick)
                delay(if (ok) refreshMs else maxOf(refreshMs, RETRY_DELAY_MS))
            }
        }
    }
}

private const val RETRY_DELAY_MS = 5_000L
