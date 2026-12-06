package com.yasliks.easy_hiddify_vpn.ui.screens.apps.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yasliks.business.apps.InstalledApp
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.uikit.components.dividedItems
import com.yasliks.easy_hiddify_vpn.uikit.components.listPanel
import com.yasliks.easy_hiddify_vpn.uikit.components.listPanelColor
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.model.AppsFilter
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun AppsTopBarActions(
    isConnected: Boolean,
    isAllSelected: Boolean,
    appsFilter: AppsFilter,
    onFilterChange: (AppsFilter) -> Unit,
    onToggleAll: () -> Unit,
) {
    var showFilterMenu by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { showFilterMenu = true }) {
            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = stringResource(id = R.string.cd_filter_apps),
                tint = if (appsFilter != AppsFilter.ALL) {
                    MaterialTheme.colorScheme.primary
                } else {
                    LocalContentColor.current
                },
            )
        }

        DropdownMenu(
            expanded = showFilterMenu,
            onDismissRequest = { showFilterMenu = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.filter_all)) },
                trailingIcon = {
                    if (appsFilter == AppsFilter.ALL) {
                        Icon(Icons.Default.Check, contentDescription = null)
                    }
                },
                onClick = {
                    onFilterChange(AppsFilter.ALL)
                    showFilterMenu = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.filter_enabled)) },
                trailingIcon = {
                    if (appsFilter == AppsFilter.ENABLED) {
                        Icon(Icons.Default.Check, contentDescription = null)
                    }
                },
                onClick = {
                    onFilterChange(AppsFilter.ENABLED)
                    showFilterMenu = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.filter_disabled)) },
                trailingIcon = {
                    if (appsFilter == AppsFilter.DISABLED) {
                        Icon(Icons.Default.Check, contentDescription = null)
                    }
                },
                onClick = {
                    onFilterChange(AppsFilter.DISABLED)
                    showFilterMenu = false
                },
            )
        }
    }

    IconButton(
        enabled = !isConnected,
        onClick = onToggleAll,
    ) {
        Icon(
            imageVector = if (!isAllSelected) {
                Icons.Default.Checklist
            } else {
                Icons.Default.ClearAll
            },
            contentDescription = stringResource(
                id = if (isAllSelected) R.string.cd_deselect_all_apps else R.string.cd_select_all_apps,
            ),
        )
    }
}

@Composable
internal fun AppsSearchField(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.search_apps_placeholder)) },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = {
            Icon(Icons.Default.Search, null)
        },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.cd_clear_app_search),
                    )
                }
            }
        },
    )
}

@Composable
internal fun AppsList(
    apps: ImmutableList<InstalledApp>?,
    isConnected: Boolean,
    onAppClick: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (apps == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .listPanel(color = MaterialTheme.colorScheme.listPanelColor),
    ) {
        dividedItems(
            items = apps,
            key = { it.packageName },
        ) { app ->
            AppListItem(
                app = app,
                isConnected = isConnected,
                onAppClick = onAppClick,
            )
        }
    }
}
