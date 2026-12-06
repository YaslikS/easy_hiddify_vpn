package com.yasliks.business.subscriptions.data

import com.yasliks.business.subscriptions.domain.Subscription

internal data class SubscriptionContent(
    val text: String,
    val subscription: Subscription,
)
