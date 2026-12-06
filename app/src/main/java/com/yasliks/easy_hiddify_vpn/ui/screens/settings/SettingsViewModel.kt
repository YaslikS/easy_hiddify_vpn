package com.yasliks.easy_hiddify_vpn.ui.screens.settings

import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yasliks.database.data.SettingsData
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.model.LanCredentialsState
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.model.SettingsEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.model.SettingsUiState
import com.yasliks.hiddify_library_lib.EasyHiddify
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val settingsDataStore: DataStore<SettingsData>,
    hiddify: EasyHiddify,
) : ViewModel() {
    private val settings = hiddify.settings
    private val credentials = MutableStateFlow<LanCredentialsState>(LanCredentialsState.Hidden)
    private var credentialsJob: Job? = null

    private val vpnSettingsChanges = merge(
        settings.dnsServer,
        settings.mtu,
        settings.enableIPv6,
        settings.bypassLan,
        settings.logLevel,
        settings.strictRoute,
        settings.enableMux,
        settings.enableLocalProxy,
        settings.enableAdBlock,
        settings.customDirectDomains,
        settings.enableFakeIp,
    )

    val state = combine(
        settingsDataStore.data,
        vpnSettingsChanges,
        credentials,
    ) { storedSettings, _, credentialsState ->
        snapshot(
            autoStartVpn = storedSettings.autoStartVpn,
            credentialsState = credentialsState,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = snapshot(
            autoStartVpn = false,
            credentialsState = LanCredentialsState.Hidden,
        ),
    )

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.Toggle -> setSwitch(setting = event.setting, enabled = event.enabled)
            is SettingsEvent.ChangeDns -> settings.setDnsServer(dns = event.value)
            is SettingsEvent.ChangeMtu -> settings.setMtu(mtuValue = event.value)
            is SettingsEvent.ChangeDomains -> settings.setCustomDirectDomains(domains = event.value)
            is SettingsEvent.ChangeLogLevel -> settings.setLogLevel(level = event.value)
            SettingsEvent.ToggleLanCredentials -> toggleLanCredentials()
        }
    }

    fun hideLanCredentials() {
        credentialsJob?.cancel()
        credentialsJob = null
        credentials.value = LanCredentialsState.Hidden
    }

    private fun snapshot(
        autoStartVpn: Boolean,
        credentialsState: LanCredentialsState,
    ): SettingsUiState = SettingsUiState(
        autoStartVpn = autoStartVpn,
        dnsServer = settings.dnsServer.value,
        mtu = settings.mtu.value,
        enableIPv6 = settings.enableIPv6.value,
        bypassLan = settings.bypassLan.value,
        logLevel = settings.logLevel.value,
        strictRoute = settings.strictRoute.value,
        enableMux = settings.enableMux.value,
        enableLocalProxy = settings.enableLocalProxy.value,
        enableAdBlock = settings.enableAdBlock.value,
        customDirectDomains = settings.customDirectDomains.value,
        enableFakeIp = settings.enableFakeIp.value,
        credentials = credentialsState,
    )

    private fun setSwitch(
        setting: SettingsEvent.Switch,
        enabled: Boolean,
    ) {
        when (setting) {
            SettingsEvent.Switch.AUTO_START -> viewModelScope.launch {
                settingsDataStore.updateData { current ->
                    current.toBuilder().setAutoStartVpn(enabled).build()
                }
            }
            SettingsEvent.Switch.IPV6 -> settings.setEnableIPv6(enable = enabled)
            SettingsEvent.Switch.BYPASS_LAN -> settings.setBypassLan(bypass = enabled)
            SettingsEvent.Switch.STRICT_ROUTE -> settings.setStrictRoute(enable = enabled)
            SettingsEvent.Switch.MUX -> settings.setEnableMux(enable = enabled)
            SettingsEvent.Switch.LOCAL_PROXY -> {
                if (!enabled) hideLanCredentials()
                settings.setEnableLocalProxy(enable = enabled)
            }
            SettingsEvent.Switch.AD_BLOCK -> settings.setEnableAdBlock(enable = enabled)
            SettingsEvent.Switch.FAKE_IP -> settings.setEnableFakeIp(enable = enabled)
        }
    }

    private fun toggleLanCredentials() {
        when (credentials.value) {
            LanCredentialsState.Loading -> return
            is LanCredentialsState.Visible -> hideLanCredentials()
            LanCredentialsState.Hidden, LanCredentialsState.Failed -> {
                credentials.value = LanCredentialsState.Loading
                credentialsJob = viewModelScope.launch {
                    credentials.value = try {
                        val entry = settings.getLanProxyCredentials()
                        LanCredentialsState.Visible(
                            username = entry.username,
                            password = entry.password,
                        )
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        LanCredentialsState.Failed
                    }
                }
            }
        }
    }
}
