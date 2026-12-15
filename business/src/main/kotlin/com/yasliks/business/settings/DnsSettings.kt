package com.yasliks.business.settings

data class DnsSettings(
    val remote: String,
    val direct: String,
    val remoteStrategy: DnsStrategy,
    val directStrategy: DnsStrategy,
)
