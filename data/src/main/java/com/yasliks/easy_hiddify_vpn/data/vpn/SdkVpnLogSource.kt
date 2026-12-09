package com.yasliks.easy_hiddify_vpn.data.vpn

import com.yasliks.business.vpn.VpnLogEntry
import com.yasliks.business.vpn.VpnLogSource
import com.yasliks.hiddify_library_lib.EasyHiddify
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class SdkVpnLogSource @Inject constructor(hiddify: EasyHiddify) : VpnLogSource {
    override val entries = hiddify.logger.logs.map { logs ->
        logs.map { log ->
            VpnLogEntry(
                id = log.id,
                severity = when (log.level) {
                    4 -> VpnLogEntry.Severity.ERROR
                    3 -> VpnLogEntry.Severity.WARNING
                    else -> VpnLogEntry.Severity.INFO
                },
                message = log.message,
            )
        }.toImmutableList()
    }
}
