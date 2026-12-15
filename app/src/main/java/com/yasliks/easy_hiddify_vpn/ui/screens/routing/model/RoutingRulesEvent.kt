package com.yasliks.easy_hiddify_vpn.ui.screens.routing.model

import com.yasliks.business.routing.RoutingRule
import com.yasliks.business.routing.BuiltInRoutingRule
import com.yasliks.business.routing.RoutingRegion

internal sealed interface RoutingRulesEvent {
    data class Edit(val rule: RoutingRule? = null) : RoutingRulesEvent
    data class ChangeDraft(val draft: RoutingRuleDraft) : RoutingRulesEvent
    data class Delete(val id: String) : RoutingRulesEvent
    data class Move(
        val id: String,
        val earlier: Boolean,
    ) : RoutingRulesEvent
    data class ToggleBuiltIn(
        val rule: BuiltInRoutingRule,
        val enabled: Boolean,
    ) : RoutingRulesEvent
    data class SetRegion(val region: RoutingRegion) : RoutingRulesEvent
    data class ToggleCustom(
        val id: String,
        val enabled: Boolean,
    ) : RoutingRulesEvent
    data object Save : RoutingRulesEvent
    data object CloseEditor : RoutingRulesEvent
}
