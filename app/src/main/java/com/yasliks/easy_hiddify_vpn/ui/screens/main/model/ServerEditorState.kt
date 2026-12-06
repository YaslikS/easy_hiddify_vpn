package com.yasliks.easy_hiddify_vpn.ui.screens.main.model

internal data class ServerEditorState(
    val serverId: Int?,
    val name: String,
    val config: String,
) {
    val serverIdNotNull: Int get() = serverId ?: 0
}
