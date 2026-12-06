package com.yasliks.business.apps

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AppSelectionGate {
    private val lock = Mutex()

    suspend fun <T> withStableSelection(action: suspend () -> T): T = lock.withLock { action() }

    suspend fun update(
        isLocked: () -> Boolean,
        change: suspend () -> Unit,
    ) {
        lock.withLock {
            if (!isLocked()) change()
        }
    }
}
