package com.yasliks.easy_hiddify_vpn.ui.screens.settings.model

import com.yasliks.business.settings.VpnSwitch

internal sealed interface SettingsEvent {
    data class Toggle(
        val setting: VpnSwitch,
        val enabled: Boolean,
    ) : SettingsEvent

    data class ChangeDns(val value: String) : SettingsEvent
    data class ChangeMtu(val value: Int) : SettingsEvent
    data class ChangeDomains(val value: String) : SettingsEvent
    data class ChangeLogLevel(val value: String) : SettingsEvent
    data object ToggleLanCredentials : SettingsEvent
}
