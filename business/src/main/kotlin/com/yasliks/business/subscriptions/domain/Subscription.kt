package com.yasliks.business.subscriptions.domain

data class Subscription(
    val url: String,
    val expiresAt: Long? = null,
    val title: String? = null,
) {
    val expiresAtNotNull: Long get() = expiresAt ?: 0L
    val titleNotNull: String get() = title.orEmpty()
}
