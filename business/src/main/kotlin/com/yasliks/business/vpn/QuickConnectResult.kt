package com.yasliks.business.vpn

sealed interface QuickConnectResult {
    data object Ignored : QuickConnectResult
    data object StopRequested : QuickConnectResult
    data object PermissionRequired : QuickConnectResult
    data class StartAttempt(val result: StartVpnResult) : QuickConnectResult
}
