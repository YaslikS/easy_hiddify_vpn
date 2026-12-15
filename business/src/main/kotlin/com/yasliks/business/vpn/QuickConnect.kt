package com.yasliks.business.vpn

import kotlinx.coroutines.sync.Mutex

class QuickConnect(private val vpn: VpnConnection) {
    private val commandLock = Mutex()

    fun requiresVpnPermission(): Boolean = vpn.requiresVpnPermission()

    suspend operator fun invoke(
        disconnectText: String,
        hasPermissions: () -> Boolean,
    ): QuickConnectResult {
        if (!commandLock.tryLock()) return QuickConnectResult.Ignored
        try {
            val status = vpn.currentStatus()
            return when {
                status.phase.isTransitioning -> QuickConnectResult.Ignored
                status.connected -> {
                    vpn.stop()
                    QuickConnectResult.StopRequested
                }
                !hasPermissions() -> QuickConnectResult.PermissionRequired
                else -> QuickConnectResult.StartAttempt(
                    result = vpn.startLastServer(disconnectText = disconnectText),
                )
            }
        } finally {
            commandLock.unlock()
        }
    }
}
