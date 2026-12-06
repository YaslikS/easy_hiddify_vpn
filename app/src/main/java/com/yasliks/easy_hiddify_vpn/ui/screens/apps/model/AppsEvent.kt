package com.yasliks.easy_hiddify_vpn.ui.screens.apps.model

import com.yas.database.data.AppDTO

internal sealed interface AppsEvent {
    data class Search(val query: String) : AppsEvent
    data class Filter(val filter: AppsFilter) : AppsEvent
    data class ToggleApp(val app: AppDTO) : AppsEvent
    data object ToggleAll : AppsEvent
}
