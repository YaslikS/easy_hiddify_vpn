package com.yasliks.easy_hiddify_vpn.feature.servers

import com.yas.database.data.ServerDTO
import com.yas.database.repo.ServerRepo
import com.yasliks.business.servers.SavedServer
import com.yasliks.business.servers.ServerRepository
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class RoomServerRepository @Inject constructor(private val repo: ServerRepo) : ServerRepository {
    override val servers = repo.getAllFlow().map { list -> list.map { it.toSavedServer() }.toImmutableList() }

    override suspend fun getServer(id: Int): SavedServer? = repo.getServer(id = id)?.toSavedServer()
    override suspend fun getAll(): List<SavedServer> = repo.getAll().map { it.toSavedServer() }

    override suspend fun save(server: SavedServer) {
        if (server.id == 0) {
            repo.insert(data = server.toDto())
        } else {
            repo.updateServerDetails(
                id = server.id,
                name = server.name,
                config = server.config,
            )
        }
    }

    override suspend fun delete(server: SavedServer) = repo.remove(data = server.toDto())
    override suspend fun clearPing() = repo.clearPing()

    override suspend fun updatePing(
        server: SavedServer,
        pingMs: Long,
    ) = repo.updatePing(
        id = server.id,
        config = server.config,
        pingMs = pingMs,
    )

    private fun SavedServer.toDto() = ServerDTO(
        id = id,
        name = name,
        config = config,
        pingMs = pingMs,
        subscriptionUrl = subscriptionUrl,
    )

    private fun ServerDTO.toSavedServer() = SavedServer(
        id = id,
        name = name,
        config = config,
        pingMs = pingMs,
        subscriptionUrl = subscriptionUrl,
    )
}
