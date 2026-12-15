package com.yasliks.business.routing

data class RoutingRule(
    val id: String,
    val match: RoutingMatch,
    val value: String,
    val action: RoutingAction,
    val enabled: Boolean = true,
)
