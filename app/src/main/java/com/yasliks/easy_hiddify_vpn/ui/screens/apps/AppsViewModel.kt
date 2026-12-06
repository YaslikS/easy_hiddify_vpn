package com.yasliks.easy_hiddify_vpn.ui.screens.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yasliks.business.apps.AppsRepository
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.model.AppsEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.model.AppsFilter
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.model.AppsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
internal class AppsViewModel @Inject constructor(
    private val repository: AppsRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val filter = MutableStateFlow(AppsFilter.ALL)

    val state = combine(
        repository.apps,
        searchQuery,
        filter,
        repository.selectionLocked,
    ) { list, query, selectedFilter, selectionLocked ->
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
            selectionLocked = selectionLocked,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = AppsUiState(
            selectionLocked = repository.isSelectionLocked(),
        ),
    )

    fun onEvent(event: AppsEvent) {
        when (event) {
            is AppsEvent.Search -> searchQuery.value = event.query
            is AppsEvent.Filter -> filter.value = event.filter
            is AppsEvent.ToggleApp -> viewModelScope.launch { repository.toggleApp(id = event.id) }
            AppsEvent.ToggleAll -> viewModelScope.launch { repository.toggleAll() }
        }
    }
}
