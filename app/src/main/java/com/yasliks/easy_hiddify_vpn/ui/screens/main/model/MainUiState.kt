package com.yasliks.easy_hiddify_vpn.ui.screens.main.model

import com.yas.database.data.ServerDTO
import com.yasliks.business.subscriptions.domain.Subscription
import com.yasliks.hiddify_library_lib.model.TrafficStats
import com.yasliks.hiddify_library_lib.model.VpnConnectionState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

internal data class MainUiState(
    val connected: Boolean,
    val connectionState: VpnConnectionState,
    val serviceActiveServerId: Int?,
    val serviceActiveServerName: String,
    val servers: ImmutableList<ServerDTO> = persistentListOf(),
    val selectedServerId: Int = 0,
    val collapsedGroups: ImmutableSet<String> = persistentSetOf(),
    val pingingServerIds: ImmutableSet<Int> = persistentSetOf(),
    val isPinging: Boolean = false,
    val editor: ServerEditorState? = null,
    val subscriptions: ImmutableList<Subscription> = persistentListOf(),
    val traffic: TrafficStats = TrafficStats(),
) {
    val activeServerId: Int?
        get() = if (connected) serviceActiveServerId ?: selectedServerId.takeIf { it != 0 } else null
}
