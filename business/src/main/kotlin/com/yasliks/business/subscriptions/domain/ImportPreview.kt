package com.yasliks.business.subscriptions.domain

import kotlinx.collections.immutable.ImmutableList

data class ImportPreview(
    val servers: ImmutableList<ImportedServer>,
    val skipped: Int,
    val subscription: Subscription? = null,
)
