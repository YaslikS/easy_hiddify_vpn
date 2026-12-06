package com.yasliks.easy_hiddify_vpn.ui.screens.apps.model

import com.yas.database.data.AppDTO
import kotlinx.collections.immutable.ImmutableList

internal data class AppsUiState(
    val apps: ImmutableList<AppDTO>? = null,
    val searchQuery: String = "",
    val filter: AppsFilter = AppsFilter.ALL,
    val allSelected: Boolean = false,
    val selectionLocked: Boolean = false,
)
