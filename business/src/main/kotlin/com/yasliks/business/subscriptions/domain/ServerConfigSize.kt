package com.yasliks.business.subscriptions.domain

object ServerConfigSize {
    private const val MAX_ROW_BYTES = 1_500_000

    fun fitsDatabase(
        name: String,
        config: String,
    ): Boolean {
        val chars = name.length.toLong() + config.length
        if (chars <= MAX_ROW_BYTES / 3) return true
        if (chars > MAX_ROW_BYTES) return false
        return name.encodeToByteArray().size + config.encodeToByteArray().size <= MAX_ROW_BYTES
    }
}
