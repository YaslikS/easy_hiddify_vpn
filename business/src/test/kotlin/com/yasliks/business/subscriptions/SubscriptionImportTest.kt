package com.yasliks.business.subscriptions

import com.yasliks.business.subscriptions.data.SubscriptionContent
import com.yasliks.business.subscriptions.domain.ImportKind
import com.yasliks.business.subscriptions.domain.ImportPreview
import com.yasliks.business.subscriptions.domain.ImportRequest
import com.yasliks.business.subscriptions.domain.Subscription
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionImportTest {
    private val request = ImportRequest(
        input = "https://example.test/servers.txt",
        kind = ImportKind.SUBSCRIPTION,
    )

    @Test
    fun cancelledRefreshLeavesTheSavedSubscriptionUntouched() = runBlocking {
        val repository = RecordingRepository()
        val downloadStarted = CompletableDeferred<Unit>()
        val importer = SubscriptionImport(
            repository = repository,
            download = {
                downloadStarted.complete(Unit)
                awaitCancellation()
            },
        )
        val refresh = launch {
            importer.save(preview = importer.preview(request = request))
        }

        downloadStarted.await()
        refresh.cancelAndJoin()

        assertTrue(repository.saves.isEmpty())
    }

    @Test
    fun refreshUpdatesStorageOnlyAfterConfirmation() = runBlocking {
        val repository = RecordingRepository()
        val importer = SubscriptionImport(
            repository = repository,
            download = { source ->
                SubscriptionContent(
                    text = "vless://id@vpn.example:443#First",
                    subscription = Subscription(url = source.toString()),
                )
            },
        )

        val preview = importer.preview(request = request)
        assertTrue(repository.saves.isEmpty())
        importer.save(preview = preview)

        assertEquals(request.input, repository.saves.single().subscription?.url)
        assertEquals("First", repository.saves.single().servers.single().name)
    }

    private class RecordingRepository : SubscriptionRepository {
        val saves = mutableListOf<ImportPreview>()
        override fun observeSubscriptions() = flowOf(persistentListOf<Subscription>())
        override suspend fun save(preview: ImportPreview) {
            saves.add(preview)
        }
        override suspend fun delete(url: String) = error("Unexpected subscription deletion")
    }
}
