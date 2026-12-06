package com.yasliks.business.servers

import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

interface ServerRepository {
    val servers: Flow<ImmutableList<SavedServer>>
    suspend fun getServer(id: Int): SavedServer?
    suspend fun getAll(): List<SavedServer>
    suspend fun save(server: SavedServer)
    suspend fun delete(server: SavedServer)
    suspend fun clearPing()

    suspend fun updatePing(
        server: SavedServer,
        pingMs: Long,
    )
}
