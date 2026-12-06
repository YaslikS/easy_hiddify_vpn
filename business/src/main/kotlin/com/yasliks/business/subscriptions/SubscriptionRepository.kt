package com.yasliks.business.subscriptions

import com.yasliks.business.subscriptions.domain.ImportPreview
import com.yasliks.business.subscriptions.domain.Subscription
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

interface SubscriptionRepository {
    fun observeSubscriptions(): Flow<ImmutableList<Subscription>>
    suspend fun save(preview: ImportPreview)
    suspend fun delete(url: String)
}
