package com.yasliks.easy_hiddify_vpn.ui.screens.logs.model

import com.yasliks.hiddify_library_lib.model.LogItem
import kotlinx.collections.immutable.ImmutableList

internal data class LogUiState(val entries: ImmutableList<LogItem>)
