package com.yasliks.easy_hiddify_vpn.ui.screens.settings.model

internal sealed interface SettingsEvent {
    data class Toggle(
        val setting: Switch,
        val enabled: Boolean,
    ) : SettingsEvent

    data class ChangeDns(val value: String) : SettingsEvent
    data class ChangeMtu(val value: Int) : SettingsEvent
    data class ChangeDomains(val value: String) : SettingsEvent
    data class ChangeLogLevel(val value: String) : SettingsEvent
    data object ToggleLanCredentials : SettingsEvent

    enum class Switch {
        AUTO_START, IPV6, BYPASS_LAN, STRICT_ROUTE, MUX, LOCAL_PROXY, AD_BLOCK, FAKE_IP,
    }
}
