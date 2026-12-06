package com.yasliks.easy_hiddify_vpn.feature

import com.yasliks.business.apps.AppsRepository
import com.yasliks.business.servers.LatencyProbe
import com.yasliks.business.servers.ServerPreferences
import com.yasliks.business.servers.ServerRepository
import com.yasliks.business.settings.SettingsRepository
import com.yasliks.business.vpn.VpnConnection
import com.yasliks.easy_hiddify_vpn.feature.apps.AndroidAppsRepository
import com.yasliks.easy_hiddify_vpn.feature.servers.DataStoreServerPreferences
import com.yasliks.easy_hiddify_vpn.feature.servers.RoomServerRepository
import com.yasliks.easy_hiddify_vpn.feature.servers.SdkLatencyProbe
import com.yasliks.easy_hiddify_vpn.feature.settings.AndroidSettingsRepository
import com.yasliks.easy_hiddify_vpn.feature.vpn.SdkVpnConnection
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface FeatureBindings {
    @Binds
    fun settings(implementation: AndroidSettingsRepository): SettingsRepository

    @Binds
    fun apps(implementation: AndroidAppsRepository): AppsRepository

    @Binds
    fun servers(implementation: RoomServerRepository): ServerRepository

    @Binds
    fun serverPreferences(implementation: DataStoreServerPreferences): ServerPreferences

    @Binds
    fun latencyProbe(implementation: SdkLatencyProbe): LatencyProbe

    @Binds
    fun vpnConnection(implementation: SdkVpnConnection): VpnConnection
}
