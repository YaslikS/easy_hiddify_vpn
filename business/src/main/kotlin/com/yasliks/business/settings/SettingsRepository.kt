package com.yasliks.business.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val initialSettings: VpnSettings
    val settings: Flow<VpnSettings>

    suspend fun setSwitch(
        setting: VpnSwitch,
        enabled: Boolean,
    )

    fun normalizeDns(input: String): String?
    fun setDnsServer(value: String)
    fun setMtu(value: Int)
    fun setCustomDirectDomains(value: String)
    fun setLogLevel(value: String)
    suspend fun getLanCredentials(): LanCredentials
}
