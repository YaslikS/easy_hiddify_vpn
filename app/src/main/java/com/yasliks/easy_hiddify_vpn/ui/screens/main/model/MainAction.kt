package com.yasliks.easy_hiddify_vpn.ui.screens.main.model

import com.yas.database.data.ServerDTO

internal sealed interface MainAction {
    data class RequestConnection(val serverId: Int) : MainAction
    data class Copy(val server: ServerDTO) : MainAction
    data class RefreshSubscription(val url: String) : MainAction
    data class DeleteSubscription(val url: String) : MainAction
    data object OpenImport : MainAction
    data object ShowEmptyServers : MainAction
}
