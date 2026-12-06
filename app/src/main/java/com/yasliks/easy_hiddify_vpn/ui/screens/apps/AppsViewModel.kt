package com.yasliks.easy_hiddify_vpn.ui.screens.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yas.database.repo.AppsRepo
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.model.AppsEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.model.AppsFilter
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.model.AppsUiState
import com.yasliks.easy_hiddify_vpn.utils.InstalledAppsSync
import com.yasliks.hiddify_library_lib.EasyHiddify
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
internal class AppsViewModel @Inject constructor(
    appsRepo: AppsRepo,
    private val installedApps: InstalledAppsSync,
    hiddify: EasyHiddify,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val filter = MutableStateFlow(AppsFilter.ALL)
    private val allApps = appsRepo.getAllFlow().onStart { installedApps.awaitInitialSync() }

    val state = combine(
        allApps,
        searchQuery,
        filter,
        hiddify.state.connected,
        hiddify.state.connectionState,
    ) { list, query, selectedFilter, connected, connection ->
        AppsUiState(
            apps = list.filter { app ->
                val matchesFilter = when (selectedFilter) {
                    AppsFilter.ALL -> true
                    AppsFilter.ENABLED -> app.isSelected
                    AppsFilter.DISABLED -> !app.isSelected
                }
                matchesFilter && (app.name.contains(query, ignoreCase = true) ||
                    app.packageName.contains(query, ignoreCase = true))
            }.toImmutableList(),
            searchQuery = query,
            filter = selectedFilter,
            allSelected = list.isNotEmpty() && list.all { it.isSelected },
            selectionLocked = connected || connection.isTransitioning,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = AppsUiState(
            selectionLocked = hiddify.state.connected.value || hiddify.state.connectionState.value.isTransitioning,
        ),
    )

    fun onEvent(event: AppsEvent) {
        when (event) {
            is AppsEvent.Search -> searchQuery.value = event.query
            is AppsEvent.Filter -> filter.value = event.filter
            is AppsEvent.ToggleApp -> viewModelScope.launch { installedApps.changeStateApp(app = event.app) }
            AppsEvent.ToggleAll -> {
                val select = !state.value.allSelected
                viewModelScope.launch { installedApps.changeAllStateApps(isSelected = select) }
            }
        }
    }
}
