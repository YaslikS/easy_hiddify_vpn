package com.yasliks.business.servers

data class SavedServer(
    val id: Int = 0,
    val name: String,
    val config: String,
    val pingMs: Long = LatencyStatus.UNTESTED,
    val subscriptionUrl: String? = null,
) {
    val subscriptionUrlNotNull: String get() = subscriptionUrl.orEmpty()
}
