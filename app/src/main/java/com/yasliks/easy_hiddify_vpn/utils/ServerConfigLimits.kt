package com.yasliks.easy_hiddify_vpn.utils

import com.yasliks.business.subscriptions.domain.ServerConfigSize

internal object ServerConfigLimits {
    private const val MAX_CLIPBOARD_CHARS = 128 * 1024

    fun fitsDatabase(
        name: String,
        config: String,
    ): Boolean = ServerConfigSize.fitsDatabase(
        name = name,
        config = config,
    )

    fun fitsClipboard(config: String): Boolean = config.length <= MAX_CLIPBOARD_CHARS
}
