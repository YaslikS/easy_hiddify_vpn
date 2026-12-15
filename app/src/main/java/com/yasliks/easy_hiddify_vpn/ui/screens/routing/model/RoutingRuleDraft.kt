package com.yasliks.easy_hiddify_vpn.ui.screens.routing.model

import com.yasliks.business.routing.RoutingAction
import com.yasliks.business.routing.RoutingMatch

internal data class RoutingRuleDraft(
    val id: String? = null,
    val match: RoutingMatch = RoutingMatch.DOMAIN_SUFFIX,
    val value: String = "",
    val action: RoutingAction = RoutingAction.DIRECT,
)
