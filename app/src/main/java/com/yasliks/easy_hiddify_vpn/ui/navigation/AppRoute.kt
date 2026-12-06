package com.yasliks.easy_hiddify_vpn.ui.navigation

import kotlinx.serialization.Serializable

internal sealed interface AppRoute {
    @Serializable
    data object Main : AppRoute

    @Serializable
    data object Apps : AppRoute

    @Serializable
    data object SettingsGraph : AppRoute

    @Serializable
    data object Settings : AppRoute

    @Serializable
    data object Logs : AppRoute
}
