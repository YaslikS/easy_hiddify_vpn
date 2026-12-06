package com.yasliks.business.servers

import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentSet

class MeasureServerLatency(
    private val servers: ServerRepository,
    private val probe: LatencyProbe,
) {
    suspend operator fun invoke(onPending: (PersistentSet<Int>) -> Unit) {
        try {
            servers.clearPing()
            val (json, links) = servers.getAll().partition { it.config.trimStart().startsWith(char = '{') }
            for (batch in links.chunked(size = probe.maxBatchSize)) {
                measure(
                    batch = batch,
                    onPending = onPending,
                )
            }
            for (server in json) {
                measure(
                    batch = listOf(element = server),
                    onPending = onPending,
                )
            }
        } finally {
            onPending(persistentSetOf())
        }
    }

    private suspend fun measure(
        batch: List<SavedServer>,
        onPending: (PersistentSet<Int>) -> Unit,
    ) {
        var pending = batch.map { it.id }.toPersistentSet()
        onPending(pending)
        probe.measureBatch(configs = batch.map { it.config }) { index, pingMs ->
            val server = batch[index]
            servers.updatePing(
                server = server,
                pingMs = pingMs,
            )
            pending = pending.removing(element = server.id)
            onPending(pending)
        }
    }
}
