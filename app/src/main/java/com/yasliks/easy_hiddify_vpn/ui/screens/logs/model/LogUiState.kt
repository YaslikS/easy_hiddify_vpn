package com.yasliks.easy_hiddify_vpn.ui.screens.logs.model

import com.yasliks.business.vpn.VpnLogEntry
import kotlinx.collections.immutable.ImmutableList

internal data class LogUiState(val entries: ImmutableList<VpnLogEntry>)
