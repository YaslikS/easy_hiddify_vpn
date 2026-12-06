package com.yasliks.business.apps

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AppSelectionGateTest {
    @Test
    fun skipsQueuedUpdateWhenVpnStartsBeforeTheLockIsReleased() = runBlocking {
        val gate = AppSelectionGate()
        val finishStart = CompletableDeferred<Unit>()
        var vpnLocked = false
        var updates = 0
        val start = launch(start = CoroutineStart.UNDISPATCHED) {
            gate.withStableSelection {
                finishStart.await()
                vpnLocked = true
            }
        }
        val update = launch(start = CoroutineStart.UNDISPATCHED) {
            gate.update(isLocked = { vpnLocked }) { updates++ }
        }

        finishStart.complete(Unit)
        start.join()
        update.join()
        assertEquals(0, updates)

        vpnLocked = false
        gate.update(isLocked = { vpnLocked }) { updates++ }
        assertEquals(1, updates)
    }
}
