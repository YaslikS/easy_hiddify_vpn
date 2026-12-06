package com.yasliks.business.vpn

enum class ConnectionPhase {
    DISCONNECTED, CONNECTING, CONNECTED, DISCONNECTING, FAILED;

    val isTransitioning: Boolean get() = this == CONNECTING || this == DISCONNECTING
}
