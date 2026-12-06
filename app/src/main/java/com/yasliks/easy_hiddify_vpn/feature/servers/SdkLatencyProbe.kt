package com.yasliks.easy_hiddify_vpn.feature.servers

import com.yasliks.business.servers.LatencyProbe
import com.yasliks.business.servers.LatencyStatus
import com.yasliks.hiddify_library_lib.EasyHiddify
import com.yasliks.hiddify_library_lib.utils.HiddifyLatencyTest
import com.yasliks.hiddify_library_lib.utils.LatencyResult
import javax.inject.Inject

internal class SdkLatencyProbe @Inject constructor(private val hiddify: EasyHiddify) : LatencyProbe {
    override val maxBatchSize = HiddifyLatencyTest.MAX_BATCH_SIZE

    override suspend fun measureBatch(
        configs: List<String>,
        onResult: suspend (Int, Long) -> Unit,
    ) {
        hiddify.latency.measureBatch(configs = configs) { index, result ->
            onResult(
                index,
                when (result) {
                    is LatencyResult.Reachable -> result.milliseconds.toLong()
                    LatencyResult.NoResponse -> LatencyStatus.NO_RESPONSE
                    LatencyResult.Failed -> LatencyStatus.FAILED
                },
            )
        }
    }
}
