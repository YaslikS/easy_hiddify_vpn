package com.yasliks.easy_hiddify_vpn.ui.screens.main

import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yas.database.data.ServerDTO
import com.yas.database.repo.ServerRepo
import com.yasliks.business.subscriptions.SubscriptionImport
import com.yasliks.database.data.SettingsData
import com.yasliks.easy_hiddify_vpn.ui.screens.main.model.MainAction
import com.yasliks.easy_hiddify_vpn.ui.screens.main.model.MainEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.main.model.MainUiState
import com.yasliks.easy_hiddify_vpn.ui.screens.main.model.ServerEditorState
import com.yasliks.easy_hiddify_vpn.utils.LatencyStatus
import com.yasliks.easy_hiddify_vpn.utils.ServerConfigLimits
import com.yasliks.easy_hiddify_vpn.utils.VpnStarter
import com.yasliks.easy_hiddify_vpn.utils.withToggledServerGroup
import com.yasliks.hiddify_library_lib.EasyHiddify
import com.yasliks.hiddify_library_lib.utils.HiddifyLatencyTest
import com.yasliks.hiddify_library_lib.utils.LatencyResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ServerViewModel @Inject constructor(
    private val serverRepo: ServerRepo,
    private val settings: DataStore<SettingsData>,
    private val hiddify: EasyHiddify,
    private val vpnStarter: VpnStarter,
    subscriptionImport: SubscriptionImport,
) : ViewModel() {

    fun startAfterPermission(
        serverId: Int,
        disconnectText: String,
    ) {
        viewModelScope.launch {
            val server = serverRepo.getServer(id = serverId) ?: return@launch
            vpnStarter.startServer(
                hiddify = hiddify,
                config = server.config,
                serverName = server.name,
                serverId = server.id,
                disconnectText = disconnectText,
            )
        }
    }

    private fun stopVpn() {
        vpnStarter.stopVpn(hiddify = hiddify)
    }

    private val isPinging = MutableStateFlow(false)
    private val pingingServerIds = MutableStateFlow<PersistentSet<Int>>(persistentSetOf())
    private var pingJob: Job? = null
    private val editor = MutableStateFlow<ServerEditorState?>(null)

    private val connection = hiddify.state
    private val connectionUpdates = combine(
        connection.connected,
        connection.connectionState,
        connection.activeServerId,
        connection.activeServerName,
    ) { connected, phase, activeId, activeName ->
        MainUiState(
            connected = connected,
            connectionState = phase,
            serviceActiveServerId = activeId,
            serviceActiveServerName = activeName,
        )
    }

    internal val state = combine(
        connectionUpdates,
        serverRepo.getAllFlow(),
        settings.data,
        combine(isPinging, pingingServerIds, ::Pair),
        editor,
    ) { connectionState, servers, storedSettings, (pinging, pingingIds), draft ->
        connectionState.copy(
            servers = servers,
            selectedServerId = servers.firstOrNull { it.id == storedSettings.lastServerId }?.id
                ?: servers.firstOrNull()?.id ?: 0,
            collapsedGroups = storedSettings.collapsedServerGroupKeysList.toPersistentSet(),
            pingingServerIds = pingingIds,
            isPinging = pinging,
            editor = draft,
        )
    }.combine(
        flow = subscriptionImport.subscriptions.onStart { emit(persistentListOf()) },
    ) { mainState, subscriptions ->
        mainState.copy(subscriptions = subscriptions)
    }.combine(flow = connection.trafficStats) { mainState, traffic ->
        mainState.copy(traffic = traffic)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = MainUiState(
            connected = connection.connected.value,
            connectionState = connection.connectionState.value,
            serviceActiveServerId = connection.activeServerId.value,
            serviceActiveServerName = connection.activeServerName.value,
            traffic = connection.trafficStats.value,
        ),
    )

    internal fun onEvent(event: MainEvent): MainAction? {
        when (event) {
            MainEvent.ToggleVpn -> return toggleVpn()
            MainEvent.ToggleLatencyTest -> pingAllServers()
            MainEvent.Import -> return MainAction.OpenImport
            MainEvent.CloseEditor -> closeEditor()
            MainEvent.SaveEditor -> saveEditor()
            is MainEvent.Connect -> return requestConnection(serverId = event.server.id)
            is MainEvent.Edit -> openEditor(server = event.server)
            is MainEvent.Copy -> return MainAction.Copy(server = event.server)
            is MainEvent.Delete -> deleteServer(server = event.server)
            is MainEvent.ToggleGroup -> toggleServerGroup(key = event.key)
            is MainEvent.RefreshSubscription -> return MainAction.RefreshSubscription(url = event.url)
            is MainEvent.DeleteSubscription -> return MainAction.DeleteSubscription(url = event.url)
            is MainEvent.EditorName -> changeEditorName(name = event.value)
            is MainEvent.EditorConfig -> changeEditorConfig(config = event.value)
        }
        return null
    }

    private fun toggleVpn(): MainAction? {
        if (connection.connectionState.value.isTransitioning) return null
        if (connection.connected.value) {
            stopVpn()
            return null
        }
        val selectedId = state.value.selectedServerId
        if (selectedId == 0) return MainAction.ShowEmptyServers
        return requestConnection(serverId = selectedId)
    }

    private fun requestConnection(serverId: Int): MainAction? {
        if (connection.connectionState.value.isTransitioning) return null
        if (connection.connected.value && serverId == currentActiveServerId()) return null
        viewModelScope.launch { setLastServerId(id = serverId) }
        return MainAction.RequestConnection(serverId = serverId)
    }

    private fun currentActiveServerId(): Int? =
        connection.activeServerId.value ?: state.value.activeServerId

    private suspend fun setLastServerId(id: Int) {
        settings.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setLastServerId(id)
                .build()
        }
    }

    fun toggleServerGroup(key: String) {
        viewModelScope.launch {
            settings.updateData { currentSettings ->
                currentSettings.withToggledServerGroup(key = key)
            }
        }
    }

    suspend fun getServer(id: Int): ServerDTO? = serverRepo.getServer(id = id)

    fun openEditor(server: ServerDTO? = null) {
        editor.value = ServerEditorState(
            serverId = server?.id,
            name = server?.name.orEmpty(),
            config = server?.config.orEmpty(),
        )
    }

    fun changeEditorName(name: String) {
        editor.update { it?.copy(name = name) }
    }

    fun changeEditorConfig(config: String) {
        editor.update { it?.copy(config = config) }
    }

    fun closeEditor() {
        editor.value = null
    }

    fun saveEditor() {
        val draft = editor.value ?: return
        if (draft.name.isBlank() || draft.config.isBlank()) return
        if (!ServerConfigLimits.fitsDatabase(
                name = draft.name,
                config = draft.config,
            )
        ) return
        closeEditor()
        viewModelScope.launch {
            if (draft.serverId == null) {
                serverRepo.insert(data = ServerDTO(
                    config = draft.config.trim(),
                    name = draft.name.trim(),
                ))
            } else {
                serverRepo.updateServerDetails(
                    id = draft.serverId,
                    name = draft.name.trim(),
                    config = draft.config.trim(),
                )
            }
        }
    }

    fun insert(servers: List<ServerDTO>) {
        viewModelScope.launch {
            serverRepo.insert(items = servers)
        }
    }

    private fun deleteServer(server: ServerDTO) {
        if (connection.connected.value && currentActiveServerId() == server.id) {
            stopVpn()
        }
        viewModelScope.launch {
            val wasSelected = state.value.selectedServerId == server.id
            serverRepo.remove(data = server)
            if (wasSelected) {
                settings.updateData { current ->
                    val remaining = serverRepo.getAll()
                    if (remaining.any { it.id == current.lastServerId }) {
                        current
                    } else {
                        current.toBuilder()
                            .setLastServerId(remaining.firstOrNull()?.id ?: 0)
                            .build()
                    }
                }
            }
        }
    }

    fun removeAll() {
        viewModelScope.launch {
            serverRepo.removeAll()
        }
    }

    fun pingAllServers() {
        pingJob?.takeIf { !it.isCompleted }?.let {
            it.cancel()
            return
        }
        pingJob = viewModelScope.launch {
            isPinging.value = true
            try {
                serverRepo.clearPing()
                val (jsonServers, uriServers) = serverRepo.getAll()
                    .partition { it.config.trimStart().startsWith(char = '{') }
                for (batch in uriServers.chunked(size = HiddifyLatencyTest.MAX_BATCH_SIZE)) {
                    checkBatch(servers = batch)
                }
                for (server in jsonServers) {
                    checkBatch(servers = listOf(element = server))
                }
            } finally {
                pingingServerIds.value = persistentSetOf()
                isPinging.value = false
            }
        }
    }

    private suspend fun checkBatch(servers: List<ServerDTO>) {
        pingingServerIds.value = servers.map { it.id }.toPersistentSet()
        hiddify.latency.measureBatch(
            configs = servers.map { it.config },
            onResult = { index, result ->
                val server = servers[index]
                serverRepo.updatePing(
                    id = server.id,
                    config = server.config,
                    pingMs = when (result) {
                        is LatencyResult.Reachable -> result.milliseconds.toLong()
                        LatencyResult.NoResponse -> LatencyStatus.NO_RESPONSE
                        LatencyResult.Failed -> LatencyStatus.FAILED
                    },
                )
                pingingServerIds.value = pingingServerIds.value.removing(element = server.id)
            },
        )
    }
}
