package com.yasliks.easy_hiddify_vpn.data.di

import com.yasliks.business.apps.AppsRepository
import com.yasliks.business.routing.RoutingRulesRepository
import com.yasliks.business.servers.LatencyProbe
import com.yasliks.business.servers.ServerPreferences
import com.yasliks.business.servers.ServerRepository
import com.yasliks.business.settings.SettingsRepository
import com.yasliks.business.subscriptions.SubscriptionRepository
import com.yasliks.business.vpn.VpnConnection
import com.yasliks.business.vpn.VpnLogSource
import com.yasliks.easy_hiddify_vpn.data.apps.AndroidAppsRepository
import com.yasliks.easy_hiddify_vpn.data.servers.DataStoreServerPreferences
import com.yasliks.easy_hiddify_vpn.data.servers.RoomServerRepository
import com.yasliks.easy_hiddify_vpn.data.servers.SdkLatencyProbe
import com.yasliks.easy_hiddify_vpn.data.settings.AndroidSettingsRepository
import com.yasliks.easy_hiddify_vpn.data.settings.SdkRoutingRulesRepository
import com.yasliks.easy_hiddify_vpn.data.subscriptions.RoomSubscriptionRepository
import com.yasliks.easy_hiddify_vpn.data.vpn.SdkVpnConnection
import com.yasliks.easy_hiddify_vpn.data.vpn.SdkVpnLogSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DataBindings {
    @Binds
    fun settings(implementation: AndroidSettingsRepository): SettingsRepository

    @Binds
    fun routingRules(implementation: SdkRoutingRulesRepository): RoutingRulesRepository

    @Binds
    fun servers(implementation: RoomServerRepository): ServerRepository

    @Binds
    fun serverPreferences(implementation: DataStoreServerPreferences): ServerPreferences

    @Binds
    fun subscriptions(implementation: RoomSubscriptionRepository): SubscriptionRepository

    @Binds
    fun apps(implementation: AndroidAppsRepository): AppsRepository

    @Binds
    fun latencyProbe(implementation: SdkLatencyProbe): LatencyProbe

    @Binds
    fun vpnConnection(implementation: SdkVpnConnection): VpnConnection

    @Binds
    fun vpnLogs(implementation: SdkVpnLogSource): VpnLogSource
}
