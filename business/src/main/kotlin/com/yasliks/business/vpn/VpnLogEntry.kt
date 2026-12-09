package com.yasliks.business.vpn

data class VpnLogEntry(
    val id: Long,
    val severity: Severity,
    val message: String,
) {
    enum class Severity { INFO, WARNING, ERROR }
}
