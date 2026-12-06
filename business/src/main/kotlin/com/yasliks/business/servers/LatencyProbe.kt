package com.yasliks.business.servers

interface LatencyProbe {
    val maxBatchSize: Int

    suspend fun measureBatch(
        configs: List<String>,
        onResult: suspend (index: Int, pingMs: Long) -> Unit,
    )
}
