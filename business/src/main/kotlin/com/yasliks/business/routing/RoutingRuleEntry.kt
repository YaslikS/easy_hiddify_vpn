package com.yasliks.business.routing

sealed interface RoutingRuleEntry {
    val id: String

    data class Custom(val rule: RoutingRule) : RoutingRuleEntry {
        override val id: String get() = rule.id
    }

    data class BuiltIn(
        override val id: String,
        val kind: BuiltInRoutingRule,
        val enabled: Boolean,
    ) : RoutingRuleEntry
}
