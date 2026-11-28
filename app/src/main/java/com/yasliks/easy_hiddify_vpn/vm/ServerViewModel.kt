package com.yasliks.easy_hiddify_vpn.vm

import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yas.database.data.ServerDTO
import com.yas.database.repo.ServerRepo
import com.yasliks.database.data.SettingsData
import com.yasliks.easy_hiddify_vpn.data.ServerEditorState
import com.yasliks.easy_hiddify_vpn.utils.LatencyStatus
import com.yasliks.easy_hiddify_vpn.utils.ServerConfigLimits
import com.yasliks.easy_hiddify_vpn.utils.withToggledServerGroup
import com.yasliks.hiddify_library_lib.EasyHiddify
import com.yasliks.hiddify_library_lib.utils.HiddifyLatencyTest
import com.yasliks.hiddify_library_lib.utils.LatencyResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ServerViewModel @Inject constructor(
    private val serverRepo: ServerRepo,
    private val settings: DataStore<SettingsData>,
    private val hiddify: EasyHiddify,
) : ViewModel() {

    private val sharingStarted = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000)

    val servers = serverRepo.getAllFlow().stateIn(
        scope = viewModelScope,
        started = sharingStarted,
        initialValue = persistentListOf(),
    )
    val subscriptions = serverRepo.subscriptions().stateIn(
        scope = viewModelScope,
        started = sharingStarted,
        initialValue = persistentListOf(),
    )

    val lastServerId = settings.data
        .map { it.lastServerId }
        .stateIn(
            scope = viewModelScope,
            started = sharingStarted,
            initialValue = 0,
        )

    val collapsedServerGroups = settings.data
        .map { it.collapsedServerGroupKeysList.toPersistentSet() }
        .stateIn(
            scope = viewModelScope,
            started = sharingStarted,
            initialValue = persistentSetOf(),
        )

    private val _isPinging = MutableStateFlow(false)
    val isPinging = _isPinging.asStateFlow()
    private val _pingingServerIds = MutableStateFlow<PersistentSet<Int>>(persistentSetOf())
    val pingingServerIds = _pingingServerIds.asStateFlow()
    private var pingJob: Job? = null
    private val _editor = MutableStateFlow<ServerEditorState?>(null)
    internal val editor = _editor.asStateFlow()

    fun setLastServerId(id: Int) {
        viewModelScope.launch {
            settings.updateData { currentSettings ->
                currentSettings.toBuilder()
                    .setLastServerId(id)
                    .build()
            }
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
        _editor.value = ServerEditorState(
            serverId = server?.id,
            name = server?.name.orEmpty(),
            config = server?.config.orEmpty(),
        )
    }

    fun changeEditorName(name: String) {
        _editor.update { it?.copy(name = name) }
    }

    fun changeEditorConfig(config: String) {
        _editor.update { it?.copy(config = config) }
    }

    fun closeEditor() {
        _editor.value = null
    }

    fun saveEditor() {
        val draft = _editor.value ?: return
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

    fun remove(server: ServerDTO) {
        viewModelScope.launch {
            serverRepo.remove(data = server)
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
            _isPinging.value = true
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
                _pingingServerIds.value = persistentSetOf()
                _isPinging.value = false
            }
        }
    }

    private suspend fun checkBatch(servers: List<ServerDTO>) {
        _pingingServerIds.value = servers.map { it.id }.toPersistentSet()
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
                _pingingServerIds.value = _pingingServerIds.value.removing(element = server.id)
            },
        )
    }
}
