package com.yasliks.business.servers

import kotlinx.collections.immutable.ImmutableSet

data class ServerSelection(
    val lastServerId: Int,
    val collapsedGroups: ImmutableSet<String>,
)

fun List<SavedServer>.resolveSelectedServerId(preferredId: Int): Int =
    firstOrNull { it.id == preferredId }?.id ?: firstOrNull()?.id ?: 0
