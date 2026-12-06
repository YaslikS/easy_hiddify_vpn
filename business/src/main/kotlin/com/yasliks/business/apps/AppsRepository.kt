package com.yasliks.business.apps

import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

interface AppsRepository {
    val apps: Flow<ImmutableList<InstalledApp>>
    val selectionLocked: Flow<Boolean>
    fun isSelectionLocked(): Boolean
    suspend fun toggleApp(id: Int)
    suspend fun toggleAll()
}
