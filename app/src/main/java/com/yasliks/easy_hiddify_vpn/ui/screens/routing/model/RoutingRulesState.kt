package com.yasliks.easy_hiddify_vpn.ui.screens.routing.model

import com.yasliks.business.routing.RoutingRuleEntry
import com.yasliks.business.routing.RoutingRegion
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

internal data class RoutingRulesState(
    val rules: ImmutableList<RoutingRuleEntry> = persistentListOf(),
    val draft: RoutingRuleDraft? = null,
    val error: Boolean = false,
    val region: RoutingRegion = RoutingRegion.NONE,
)
