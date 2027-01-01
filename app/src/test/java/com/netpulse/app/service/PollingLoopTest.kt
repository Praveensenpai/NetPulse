package com.netpulse.app.service

import com.netpulse.app.core.recoverMonitoringFailure
import com.netpulse.app.core.retryMonitoringFailures
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PollingLoopTest {

    @Test
    fun `pause waits for the prior worker before resuming`() = runTest {
        val poller = PollingLoop(1_000L) { throw AssertionError(it) }
        val finishCleanup = CompletableDeferred<Unit>()
        var workers = 0
        var maxWorkers = 0
        var starts = 0
        val runner = backgroundScope.launch {
            poller.run({}) {
                starts++
                workers++
                maxWorkers = maxOf(maxWorkers, workers)
                try {
                    awaitCancellation()
                } finally {
                    withContext(NonCancellable) { finishCleanup.await() }
                    workers--
                }
            }
        }
        poller.setActive(true)
        runCurrent()
        poller.setActive(false)
        runCurrent()
        poller.setActive(true)
        runCurrent()
        assertEquals(1, starts)
        finishCleanup.complete(Unit)
        runCurrent()
        assertEquals(2, starts)
        assertEquals(1, maxWorkers)
        runner.cancel()
        runCurrent()
    }

    @Test
    fun `explicit stop resets next session even when state changes immediately`() = runTest {
        val resets = mutableListOf<Boolean>()
        val poller = PollingLoop(1_000L) { throw AssertionError(it) }
        val runner = backgroundScope.launch { poller.run({ resets += it }) { awaitCancellation() } }
        poller.setActive(true)
        runCurrent()
        poller.stop()
        poller.setActive(true)
        runCurrent()
        assertEquals(listOf(false, true), resets)
        runner.cancel()
    }

    @Test
    fun `tick retries after storage and platform failures`() = runTest {
        val failures = mutableListOf<Throwable>()
        var ticks = 0
        val poller = PollingLoop(1_000L, { failures += it })
        val runner = backgroundScope.launch {
            poller.run({}) {
                when (++ticks) {
                    1 -> throw IOException("disk busy")
                    2 -> throw IllegalStateException("platform unavailable")
                }
            }
        }
        poller.setActive(true)
        runCurrent()
        assertEquals(1, ticks)
        advanceTimeBy(5_000L)
        runCurrent()
        assertEquals(2, ticks)
        advanceTimeBy(5_000L)
        runCurrent()
        assertEquals(3, ticks)
        assertEquals(2, failures.size)
        runner.cancel()
    }

    @Test
    fun `recoverable failure never swallows cancellation or fatal errors`() = runTest {
        val failures = mutableListOf<Throwable>()
        assertFalse(recoverMonitoringFailure({ failures += it }) { throw IOException("disk") })
        assertTrue(recoverMonitoringFailure({ failures += it }) {})
        try {
            recoverMonitoringFailure({ failures += it }) { throw CancellationException("stopped") }
            fail("Cancellation must escape")
        } catch (_: CancellationException) {
        }
        try {
            recoverMonitoringFailure({ failures += it }) { throw AssertionError("fatal") }
            fail("Fatal errors must escape")
        } catch (error: AssertionError) {
            assertEquals("fatal", error.message)
        }
        assertEquals(1, failures.size)
    }

    @Test
    fun `observer resubscribes after transient read failure`() = runTest {
        var attempts = 0
        val failures = mutableListOf<Throwable>()
        val values = flow {
            if (++attempts == 1) throw IOException("read busy")
            emit(7)
        }.retryMonitoringFailures({ failures += it }).toList()
        assertEquals(listOf(7), values)
        assertEquals(2, attempts)
        assertEquals(1, failures.size)
    }

    @Test
    fun `failed usage write does not discard pending counters`() = runTest {
        var consumed = 0
        try {
            commitUsage(write = { throw IOException("storage busy") }, consume = { consumed++ })
            fail("Write failure must propagate to the retry handler")
        } catch (_: IOException) {
        }
        assertEquals(0, consumed)
        commitUsage(write = {}, consume = { consumed++ })
        assertEquals(1, consumed)
    }

    @Test
    fun `a pause does not interrupt acknowledgement of a durable write`() = runTest {
        val finishWrite = CompletableDeferred<Unit>()
        var consumed = 0
        val job = launch {
            commitUsage(write = { finishWrite.await() }, consume = { consumed++ })
        }
        runCurrent()
        job.cancel()
        finishWrite.complete(Unit)
        job.join()
        assertEquals(1, consumed)
        assertTrue(job.isCancelled)
    }
}
