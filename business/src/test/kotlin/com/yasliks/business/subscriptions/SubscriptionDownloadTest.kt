package com.yasliks.business.subscriptions

import com.yasliks.business.subscriptions.data.SubscriptionDownload
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Request
import okhttp3.Response
import okio.Timeout
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.URI
import java.util.concurrent.atomic.AtomicBoolean

class SubscriptionDownloadTest {
    private val source = URI("https://example.test/subscription")

    @Test
    fun deadlineCancelsTheCallAndReportsTimeout() {
        val call = PendingCall(request = Request.Builder().url(source.toString()).build())
        assertThrows(SocketTimeoutException::class.java) {
            runBlocking {
                SubscriptionDownload.fetch(
                    source = source,
                    callFactory = Call.Factory { call },
                    deadlineMillis = 250,
                )
            }
        }
        assertTrue(call.isCanceled())
    }

    @Test
    fun cancellingTheDownloadCancelsTheCall() = runBlocking {
        val created = CompletableDeferred<PendingCall>()
        val download = launch {
            SubscriptionDownload.fetch(
                source = source,
                callFactory = Call.Factory { request ->
                    PendingCall(request = request).also { created.complete(it) }
                },
            )
        }
        val call = withTimeout(timeMillis = 5_000) { created.await() }
        download.cancelAndJoin()
        assertTrue(call.isCanceled())
    }

    private class PendingCall(private val request: Request) : Call {
        private val cancelled = AtomicBoolean(false)
        override fun request(): Request = request
        override fun execute(): Response = error("Unexpected synchronous call")
        override fun enqueue(responseCallback: Callback) = Unit
        override fun cancel() {
            cancelled.set(true)
        }
        override fun isExecuted(): Boolean = true
        override fun isCanceled(): Boolean = cancelled.get()
        override fun timeout(): Timeout = Timeout.NONE
        override fun clone(): Call = PendingCall(request = request)
    }
}
