package com.yasliks.business.settings

data class TlsPadding(
    val enabled: Boolean = false,
    val size: IntRange = 1..1500,
)
