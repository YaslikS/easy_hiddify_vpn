package com.yasliks.business.vpn

import com.yasliks.business.servers.SavedServer
import kotlinx.coroutines.flow.Flow

interface VpnConnection {
    val status: Flow<VpnStatus>
    val traffic: Flow<VpnTraffic>
    fun currentStatus(): VpnStatus
    fun currentTraffic(): VpnTraffic

    suspend fun start(
        server: SavedServer,
        disconnectText: String,
    ): StartVpnResult

    suspend fun startLastServer(disconnectText: String): StartVpnResult
    suspend fun startAutomatically(disconnectText: String): StartVpnResult?

    fun stop()
}
