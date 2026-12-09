package com.yasliks.easy_hiddify_vpn.data.settings

import androidx.datastore.core.DataStore
import com.yasliks.business.settings.LanCredentials
import com.yasliks.business.settings.SettingsRepository
import com.yasliks.business.settings.VpnSettings
import com.yasliks.business.settings.VpnSwitch
import com.yasliks.database.data.SettingsData
import com.yasliks.hiddify_library_lib.EasyHiddify
import com.yasliks.hiddify_library_lib.utils.DnsServerAddress
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.merge
import javax.inject.Inject

internal class AndroidSettingsRepository @Inject constructor(
    private val store: DataStore<SettingsData>,
    hiddify: EasyHiddify,
) : SettingsRepository {
    private val vpn = hiddify.settings

    override val initialSettings: VpnSettings
        get() = snapshot(autoStartVpn = false)

    override val settings = combine(
        store.data,
        merge(
            vpn.dnsServer,
            vpn.mtu,
            vpn.enableIPv6,
            vpn.bypassLan,
            vpn.logLevel,
            vpn.strictRoute,
            vpn.enableMux,
            vpn.enableLocalProxy,
            vpn.enableAdBlock,
            vpn.customDirectDomains,
            vpn.enableFakeIp,
        ),
    ) { stored, _ -> snapshot(autoStartVpn = stored.autoStartVpn) }

    override suspend fun setSwitch(
        setting: VpnSwitch,
        enabled: Boolean,
    ) {
        when (setting) {
            VpnSwitch.AUTO_START -> store.updateData { current ->
                current.toBuilder().setAutoStartVpn(enabled).build()
            }
            VpnSwitch.IPV6 -> vpn.setEnableIPv6(enable = enabled)
            VpnSwitch.BYPASS_LAN -> vpn.setBypassLan(bypass = enabled)
            VpnSwitch.STRICT_ROUTE -> vpn.setStrictRoute(enable = enabled)
            VpnSwitch.MUX -> vpn.setEnableMux(enable = enabled)
            VpnSwitch.LOCAL_PROXY -> vpn.setEnableLocalProxy(enable = enabled)
            VpnSwitch.AD_BLOCK -> vpn.setEnableAdBlock(enable = enabled)
            VpnSwitch.FAKE_IP -> vpn.setEnableFakeIp(enable = enabled)
        }
    }

    override fun normalizeDns(input: String): String? = DnsServerAddress.normalize(input = input)
    override fun setDnsServer(value: String) = vpn.setDnsServer(dns = value)
    override fun setMtu(value: Int) = vpn.setMtu(mtuValue = value)
    override fun setCustomDirectDomains(value: String) = vpn.setCustomDirectDomains(domains = value)
    override fun setLogLevel(value: String) = vpn.setLogLevel(level = value)

    override suspend fun getLanCredentials(): LanCredentials {
        val entry = vpn.getLanProxyCredentials()
        return LanCredentials(
            username = entry.username,
            password = entry.password,
        )
    }

    private fun snapshot(autoStartVpn: Boolean) = VpnSettings(
        autoStartVpn = autoStartVpn,
        dnsServer = vpn.dnsServer.value,
        mtu = vpn.mtu.value,
        enableIPv6 = vpn.enableIPv6.value,
        bypassLan = vpn.bypassLan.value,
        logLevel = vpn.logLevel.value,
        strictRoute = vpn.strictRoute.value,
        enableMux = vpn.enableMux.value,
        enableLocalProxy = vpn.enableLocalProxy.value,
        enableAdBlock = vpn.enableAdBlock.value,
        customDirectDomains = vpn.customDirectDomains.value,
        enableFakeIp = vpn.enableFakeIp.value,
    )
}
