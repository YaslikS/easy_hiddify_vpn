package com.yasliks.business.vpn

import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

interface VpnLogSource {
    val entries: Flow<ImmutableList<VpnLogEntry>>
}
