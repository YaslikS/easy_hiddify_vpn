package com.yasliks.easy_hiddify_vpn.feature.servers

import androidx.datastore.core.DataStore
import com.yasliks.business.servers.ServerPreferences
import com.yasliks.business.servers.ServerSelection
import com.yasliks.database.data.SettingsData
import com.yasliks.easy_hiddify_vpn.utils.withToggledServerGroup
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class DataStoreServerPreferences @Inject constructor(
    private val store: DataStore<SettingsData>,
) : ServerPreferences {
    override val selection = store.data.map {
        ServerSelection(
            lastServerId = it.lastServerId,
            collapsedGroups = it.collapsedServerGroupKeysList.toPersistentSet(),
        )
    }

    override suspend fun updateSelectedServer(transform: suspend (Int) -> Int) {
        store.updateData { current ->
            val selected = transform(current.lastServerId)
            if (selected == current.lastServerId) current else current.toBuilder().setLastServerId(selected).build()
        }
    }

    override suspend fun toggleGroup(key: String) {
        store.updateData { current -> current.withToggledServerGroup(key = key) }
    }
}
