package com.yasliks.business.servers

import com.yasliks.business.vpn.VpnConnection

class DeleteServer(
    private val servers: ServerRepository,
    private val preferences: ServerPreferences,
    private val vpn: VpnConnection,
) {
    suspend operator fun invoke(
        server: SavedServer,
        selectedServerId: Int,
    ) {
        val status = vpn.currentStatus()
        if (status.connected && (status.activeServerId ?: selectedServerId) == server.id) {
            vpn.stop()
        }
        servers.delete(server = server)
        preferences.updateSelectedServer { storedId ->
            if (storedId == server.id || selectedServerId == server.id) {
                servers.getAll().resolveSelectedServerId(preferredId = storedId)
            } else {
                storedId
            }
        }
    }
}
