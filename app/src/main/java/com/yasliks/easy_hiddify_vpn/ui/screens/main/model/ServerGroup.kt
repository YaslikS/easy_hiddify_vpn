package com.yasliks.easy_hiddify_vpn.ui.screens.main.model

import com.yasliks.business.servers.SavedServer
import com.yasliks.easy_hiddify_vpn.utils.serverGroupKey
import kotlinx.collections.immutable.ImmutableList

internal data class ServerGroup(
    val subscriptionUrl: String,
    val servers: ImmutableList<SavedServer>,
) {
    val key: String = serverGroupKey(subscriptionUrl = subscriptionUrl)
}
