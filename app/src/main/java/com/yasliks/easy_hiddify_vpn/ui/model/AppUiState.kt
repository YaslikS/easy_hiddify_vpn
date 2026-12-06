package com.yasliks.easy_hiddify_vpn.ui.model

import com.yasliks.easy_hiddify_vpn.ui.components.base.AppRoute

internal data class AppUiState(
    val isConnected: Boolean,
    val currentRoute: AppRoute = AppRoute.Main,
    val showPermissionDialog: Boolean = false,
    val showEmptyServerDialog: Boolean = false,
)
