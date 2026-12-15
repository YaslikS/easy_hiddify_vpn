package com.yasliks.easy_hiddify_vpn.data.vpn

import com.yasliks.business.servers.SavedServer
import com.yasliks.business.vpn.ConnectionPhase
import com.yasliks.business.vpn.StartVpnResult
import com.yasliks.business.vpn.VpnConnection
import com.yasliks.business.vpn.VpnStatus
import com.yasliks.business.vpn.VpnTraffic
import com.yasliks.hiddify_library_lib.EasyHiddify
import com.yasliks.hiddify_library_lib.model.TrafficStats
import com.yasliks.hiddify_library_lib.model.VpnConnectionState
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class SdkVpnConnection @Inject constructor(
    hiddify: EasyHiddify,
    private val starter: VpnStarter,
) : VpnConnection {
    private val sdkState = hiddify.state
    private val settings = hiddify.settings
    override fun requiresVpnPermission(): Boolean = !settings.proxyOnly.value
    override val status = combine(
        sdkState.connected,
        sdkState.connectionState,
        sdkState.activeServerId,
        sdkState.activeServerName,
    ) { connected, phase, id, name ->
        VpnStatus(
            connected = connected,
            phase = phase.toConnectionPhase(),
            activeServerId = id,
            activeServerName = name,
        )
    }
    override val traffic = sdkState.trafficStats.map { it.toVpnTraffic() }

    override fun currentStatus(): VpnStatus = VpnStatus(
        connected = sdkState.connected.value,
        phase = sdkState.connectionState.value.toConnectionPhase(),
        activeServerId = sdkState.activeServerId.value,
        activeServerName = sdkState.activeServerName.value,
    )

    override fun currentTraffic(): VpnTraffic = sdkState.trafficStats.value.toVpnTraffic()

    override suspend fun start(
        server: SavedServer,
        disconnectText: String,
    ): StartVpnResult = starter.startServer(
        config = server.config,
        serverName = server.name,
        serverId = server.id,
        disconnectText = disconnectText,
    )

    override suspend fun startManual(
        server: SavedServer,
        disconnectText: String,
    ): StartVpnResult = starter.startServer(
        config = server.config,
        serverName = server.name,
        serverId = server.id,
        disconnectText = disconnectText,
        allowSubscriptionAuto = false,
    )

    override suspend fun startLastServer(disconnectText: String): StartVpnResult =
        starter.startLastServer(disconnectText = disconnectText)

    override suspend fun startAutomatically(disconnectText: String): StartVpnResult? =
        starter.startAutomatically(disconnectText = disconnectText)

    override fun stop() = starter.stopVpn()

    private fun TrafficStats.toVpnTraffic() = VpnTraffic(
        downloadSpeed = getDownlinkSpeed(),
        downloadTotal = getDownlinkTotal(),
        uploadSpeed = getUplinkSpeed(),
        uploadTotal = getUplinkTotal(),
    )

    private fun VpnConnectionState.toConnectionPhase(): ConnectionPhase = when (this) {
        VpnConnectionState.DISCONNECTED -> ConnectionPhase.DISCONNECTED
        VpnConnectionState.CONNECTING -> ConnectionPhase.CONNECTING
        VpnConnectionState.CONNECTED -> ConnectionPhase.CONNECTED
        VpnConnectionState.DISCONNECTING -> ConnectionPhase.DISCONNECTING
        VpnConnectionState.FAILED -> ConnectionPhase.FAILED
    }
}
