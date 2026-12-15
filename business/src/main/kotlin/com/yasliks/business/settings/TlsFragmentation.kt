package com.yasliks.business.settings

data class TlsFragmentation(
    val enabled: Boolean = false,
    val packets: FragmentPackets = FragmentPackets.TLS_HELLO,
    val size: IntRange = 10..30,
    val delayMs: IntRange = 2..8,
)
