package com.yasliks.business.vpn

data class VpnStatus(
    val connected: Boolean,
    val phase: ConnectionPhase,
    val activeServerId: Int?,
    val activeServerName: String,
)
