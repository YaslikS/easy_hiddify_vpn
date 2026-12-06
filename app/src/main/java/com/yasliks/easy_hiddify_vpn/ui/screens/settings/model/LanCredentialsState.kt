package com.yasliks.easy_hiddify_vpn.ui.screens.settings.model

internal sealed interface LanCredentialsState {
    data object Hidden : LanCredentialsState
    data object Loading : LanCredentialsState
    data object Failed : LanCredentialsState

    data class Visible(
        val username: String,
        val password: String,
    ) : LanCredentialsState
}
