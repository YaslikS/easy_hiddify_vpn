package com.yasliks.business.subscriptions.domain

data class ImportRequest(
    val input: String,
    val kind: ImportKind,
) {
    val isSubscription: Boolean
        get() = kind == ImportKind.SUBSCRIPTION ||
            (kind == ImportKind.AUTO && input.trim().startsWith(prefix = "https://", ignoreCase = true))
}
