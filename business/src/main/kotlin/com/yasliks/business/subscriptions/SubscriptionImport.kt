package com.yasliks.business.subscriptions

import com.yasliks.business.subscriptions.data.SubscriptionDownload
import com.yasliks.business.subscriptions.data.SubscriptionContent
import com.yasliks.business.subscriptions.domain.ImportKind
import com.yasliks.business.subscriptions.domain.ImportParser
import com.yasliks.business.subscriptions.domain.ImportPreview
import com.yasliks.business.subscriptions.domain.ImportRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URI

class SubscriptionImport internal constructor(
    private val repository: SubscriptionRepository,
    private val download: suspend (URI) -> SubscriptionContent,
) {
    constructor(repository: SubscriptionRepository) : this(
        repository = repository,
        download = { SubscriptionDownload.fetch(source = it) },
    )

    val subscriptions = repository.observeSubscriptions()

    suspend fun preview(request: ImportRequest): ImportPreview {
        val content = if (request.isSubscription) {
            download(SubscriptionDownload.parseUrl(input = request.input))
        } else {
            null
        }
        val preview = withContext(context = Dispatchers.Default) {
            ImportParser.parse(input = content?.text ?: request.input)
        }
        require(preview.servers.isNotEmpty())
        require(request.kind != ImportKind.SERVER || (preview.servers.size == 1 && preview.skipped == 0))
        return preview.copy(subscription = content?.subscription)
    }

    suspend fun save(preview: ImportPreview) {
        repository.save(preview = preview)
    }

    suspend fun delete(url: String) {
        repository.delete(url = url)
    }
}
