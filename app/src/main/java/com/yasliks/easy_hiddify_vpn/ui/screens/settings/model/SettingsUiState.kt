package com.yasliks.easy_hiddify_vpn.ui.screens.settings.model

internal data class SettingsUiState(
    val autoStartVpn: Boolean,
    val dnsServer: String,
    val mtu: Int,
    val enableIPv6: Boolean,
    val bypassLan: Boolean,
    val logLevel: String,
    val strictRoute: Boolean,
    val enableMux: Boolean,
    val enableLocalProxy: Boolean,
    val enableAdBlock: Boolean,
    val customDirectDomains: String,
    val enableFakeIp: Boolean,
    val credentials: LanCredentialsState,
)
