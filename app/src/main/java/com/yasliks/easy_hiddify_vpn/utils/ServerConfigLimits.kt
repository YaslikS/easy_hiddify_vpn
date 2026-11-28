package com.yasliks.easy_hiddify_vpn.utils

internal object ServerConfigLimits {
    private const val MAX_ROW_BYTES = 1_500_000
    private const val MAX_CLIPBOARD_CHARS = 128 * 1024

    fun fitsDatabase(
        name: String,
        config: String,
    ): Boolean {
        val chars = name.length.toLong() + config.length
        if (chars <= MAX_ROW_BYTES / 3) return true
        if (chars > MAX_ROW_BYTES) return false
        return name.encodeToByteArray().size + config.encodeToByteArray().size <= MAX_ROW_BYTES
    }

    fun fitsClipboard(config: String): Boolean = config.length <= MAX_CLIPBOARD_CHARS
}
