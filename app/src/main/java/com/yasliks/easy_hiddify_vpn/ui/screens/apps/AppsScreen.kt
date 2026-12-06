package com.yasliks.easy_hiddify_vpn.ui.screens.apps

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.uikit.components.ScreenWrapper
import com.yasliks.easy_hiddify_vpn.uikit.components.TopBar
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.components.AppsList
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.components.AppsSearchField
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.components.AppsTopBarActions
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.model.AppsEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.model.AppsUiState

@Composable
internal fun AppsRoute(viewModel: AppsViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AppsContent(
        state = state,
        onEvent = viewModel::onEvent,
    )
}

@Composable
private fun AppsContent(
    state: AppsUiState,
    onEvent: (AppsEvent) -> Unit,
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    ScreenWrapper(
        title = stringResource(R.string.tunneling),
        showTopBar = !isLandscape,
        actions = {
            AppsTopBarActions(
                isConnected = state.selectionLocked,
                isAllSelected = state.allSelected,
                appsFilter = state.filter,
                onFilterChange = { onEvent(AppsEvent.Filter(filter = it)) },
                onToggleAll = { onEvent(AppsEvent.ToggleAll) },
            )
        },
    ) { innerPadding ->
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(.4f)
                        .fillMaxHeight()
                ) {
                    TopBar(
                        title = stringResource(R.string.tunneling),
                        actions = {
                            AppsTopBarActions(
                                isConnected = state.selectionLocked,
                                isAllSelected = state.allSelected,
                                appsFilter = state.filter,
                                onFilterChange = { onEvent(AppsEvent.Filter(filter = it)) },
                                onToggleAll = { onEvent(AppsEvent.ToggleAll) },
                            )
                        },
                    )
                    AppsSearchField(
                        searchQuery = state.searchQuery,
                        onQueryChange = { onEvent(AppsEvent.Search(query = it)) },
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                AppsList(
                    apps = state.apps,
                    isConnected = state.selectionLocked,
                    onAppClick = { onEvent(AppsEvent.ToggleApp(id = it.id)) },
                    modifier = Modifier
                        .weight(.6f)
                        .statusBarsPadding()
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                AppsSearchField(
                    searchQuery = state.searchQuery,
                    onQueryChange = { onEvent(AppsEvent.Search(query = it)) },
                    modifier = Modifier.padding(top = innerPadding.calculateTopPadding())
                )
                AppsList(
                    apps = state.apps,
                    isConnected = state.selectionLocked,
                    onAppClick = { onEvent(AppsEvent.ToggleApp(id = it.id)) },
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }
    }
}
