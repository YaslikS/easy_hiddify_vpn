package com.yasliks.easy_hiddify_vpn.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yasliks.easy_hiddify_vpn.ui.components.base.AppRoute
import com.yasliks.easy_hiddify_vpn.ui.model.AppUiState
import com.yasliks.hiddify_library_lib.EasyHiddify
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
internal class AppViewModel @Inject constructor(hiddify: EasyHiddify) : ViewModel() {
    private val screenState = MutableStateFlow(AppUiState(isConnected = hiddify.state.connected.value))
    val state = combine(
        screenState,
        hiddify.state.connected,
    ) { screen, connected ->
        screen.copy(isConnected = connected)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = screenState.value,
    )

    fun navigateTo(route: AppRoute) {
        screenState.update { it.copy(currentRoute = route) }
    }

    fun setShowPermissionDialog(show: Boolean) {
        screenState.update { it.copy(showPermissionDialog = show) }
    }

    fun setShowEmptyServerDialog(show: Boolean) {
        screenState.update { it.copy(showEmptyServerDialog = show) }
    }
}
