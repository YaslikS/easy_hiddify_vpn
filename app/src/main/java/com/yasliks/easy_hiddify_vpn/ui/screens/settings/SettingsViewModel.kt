package com.yasliks.easy_hiddify_vpn.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yasliks.business.settings.SettingsRepository
import com.yasliks.business.settings.VpnSwitch
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.model.LanCredentialsState
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.model.SettingsEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.model.SettingsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
) : ViewModel() {
    private val credentials = MutableStateFlow<LanCredentialsState>(LanCredentialsState.Hidden)
    private var credentialsJob: Job? = null

    val state = combine(
        repository.settings,
        credentials,
    ) { settings, credentialsState ->
        SettingsUiState(
            settings = settings,
            credentials = if (settings.enableLocalProxy) credentialsState else LanCredentialsState.Hidden,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SettingsUiState(
            settings = repository.initialSettings,
            credentials = LanCredentialsState.Hidden,
        ),
    )

    fun normalizeDns(input: String): String? = repository.normalizeDns(input = input)

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.Toggle -> setSwitch(setting = event.setting, enabled = event.enabled)
            is SettingsEvent.ChangeDns -> repository.setDnsServer(value = event.value)
            is SettingsEvent.ChangeMtu -> repository.setMtu(value = event.value)
            is SettingsEvent.ChangeDomains -> repository.setCustomDirectDomains(value = event.value)
            is SettingsEvent.ChangeLogLevel -> repository.setLogLevel(value = event.value)
            SettingsEvent.ToggleLanCredentials -> toggleLanCredentials()
        }
    }

    fun hideLanCredentials() {
        credentialsJob?.cancel()
        credentialsJob = null
        credentials.value = LanCredentialsState.Hidden
    }

    private fun setSwitch(
        setting: VpnSwitch,
        enabled: Boolean,
    ) {
        if (setting == VpnSwitch.LOCAL_PROXY && !enabled) hideLanCredentials()
        viewModelScope.launch {
            repository.setSwitch(
                setting = setting,
                enabled = enabled,
            )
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
                        val entry = repository.getLanCredentials()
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
