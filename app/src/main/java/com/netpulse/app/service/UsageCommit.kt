package com.netpulse.app.service

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** A durable write and its counter acknowledgement must finish together. */
internal suspend fun commitUsage(write: suspend () -> Unit, consume: () -> Unit) {
    withContext(NonCancellable) {
        write()
        consume()
    }
    currentCoroutineContext().ensureActive()
}
