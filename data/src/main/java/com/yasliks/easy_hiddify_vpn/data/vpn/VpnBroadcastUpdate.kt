package com.yasliks.easy_hiddify_vpn.data.vpn

import android.content.Intent
import com.yasliks.hiddify_library_lib.prefs.HiddifyPrefs

sealed interface VpnBroadcastUpdate {
    data class Connection(val connected: Boolean) : VpnBroadcastUpdate
    data class Traffic(
        val downloadBytesPerSecond: Long,
        val uploadBytesPerSecond: Long,
    ) : VpnBroadcastUpdate
}

fun Intent.toVpnBroadcastUpdate(): VpnBroadcastUpdate? = when (action) {
    HiddifyPrefs.ACTION_VPN_STATE -> VpnBroadcastUpdate.Connection(
        connected = getBooleanExtra(HiddifyPrefs.EXTRA_IS_CONNECTED, false),
    )
    HiddifyPrefs.ACTION_VPN_TRAFFIC -> VpnBroadcastUpdate.Traffic(
        downloadBytesPerSecond = getLongExtra(HiddifyPrefs.EXTRA_DOWNLINK_SPEED, 0L),
        uploadBytesPerSecond = getLongExtra(HiddifyPrefs.EXTRA_UPLINK_SPEED, 0L),
    )
    else -> null
}
