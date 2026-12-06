package com.yasliks.easy_hiddify_vpn.ui.screens.apps.model

internal sealed interface AppsEvent {
    data class Search(val query: String) : AppsEvent
    data class Filter(val filter: AppsFilter) : AppsEvent
    data class ToggleApp(val id: Int) : AppsEvent
    data object ToggleAll : AppsEvent
}
