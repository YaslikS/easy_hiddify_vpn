package com.yasliks.business.settings

data class ProxyOptions(
    val localEnabled: Boolean = false,
    val requireLocalPassword: Boolean = false,
    val localPort: Int = 12334,
    val lanPort: Int = 10808,
)
