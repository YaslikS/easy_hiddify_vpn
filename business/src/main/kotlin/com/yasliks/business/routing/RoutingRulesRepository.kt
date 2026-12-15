package com.yasliks.business.routing

import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

interface RoutingRulesRepository {
    val rules: Flow<ImmutableList<RoutingRuleEntry>>
    val region: Flow<RoutingRegion>

    fun setRegion(region: RoutingRegion)

    fun move(
        id: String,
        earlier: Boolean,
    )

    fun setBuiltInEnabled(
        rule: BuiltInRoutingRule,
        enabled: Boolean,
    )

    fun normalize(
        match: RoutingMatch,
        value: String,
    ): String?

    fun update(transform: (List<RoutingRule>) -> List<RoutingRule>): Boolean
}
