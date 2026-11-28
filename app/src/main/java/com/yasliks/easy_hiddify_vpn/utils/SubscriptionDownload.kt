package com.yasliks.easy_hiddify_vpn.utils

import com.yas.database.data.SubscriptionDTO
import com.yasliks.easy_hiddify_vpn.data.SubscriptionContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.ProtocolException
import java.net.SocketTimeoutException
import java.net.URI
import java.util.Base64
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resumeWithException

internal object SubscriptionDownload {
    private const val IO_TIMEOUT_SECONDS = 10L
    private const val DEADLINE_MS = 20_000L
    private const val MAX_REQUESTS = 6
    private val redirects = setOf(301, 302, 303, 307, 308)
    private val httpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(false)
            .connectTimeout(IO_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(IO_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                var request = chain.request()
                repeat(times = MAX_REQUESTS) {
                    val response = chain.proceed(request)
                    if (response.code !in redirects) return@addInterceptor response
                    request = response.use {
                        try {
                            val location = checkNotNull(response.header("Location"))
                            val next = parseUrl(input = request.url.toUri().resolve(location).toString())
                            request.newBuilder().url(next.toString()).build()
                        } catch (error: Exception) {
                            throw ProtocolException("Invalid subscription redirect.").apply { initCause(error) }
                        }
                    }
                }
                throw ProtocolException("Too many subscription redirects.")
            }
            .build()
    }

    internal fun parseTitle(header: String?): String? {
        val value = header?.trim()?.takeIf { it.isNotEmpty() && it.length <= 1024 } ?: return null
        val title = if (value.startsWith("base64:", ignoreCase = true)) {
            val encoded = value.substringAfter(':').trim()
            sequenceOf(Base64.getDecoder(), Base64.getUrlDecoder()).firstNotNullOfOrNull { decoder ->
                runCatching { decoder.decode(encoded).decodeToString(throwOnInvalidSequence = true) }.getOrNull()
            } ?: return null
        } else value
        return title.filterNot { it.isISOControl() }.trim().take(120).takeIf { it.isNotEmpty() }
    }

    internal fun fallbackTitle(url: String): String? {
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        return uri.path?.substringAfterLast('/')?.takeIf { it.endsWith(".txt", ignoreCase = true) }
            ?.dropLast(4)?.let { parseTitle(header = it) } ?: uri.host
    }

    internal fun parseExpiry(header: String?): Long? = header?.split(';')
        ?.firstOrNull { it.substringBefore('=').trim().equals("expire", ignoreCase = true) }
        ?.substringAfter('=', "")?.trim()?.toLongOrNull()
        ?.takeIf { it in 1..253402300799L }

    fun parseUrl(input: String): URI = URI(input.trim().also { require(it.length <= 8_192) }).also {
        require(it.scheme.equals("https", ignoreCase = true) && it.host != null)
        require(it.rawUserInfo == null && it.rawFragment == null)
        require(it.port == -1 || it.port in 1..65_535)
    }.normalize()

    suspend fun fetch(
        source: URI,
        callFactory: Call.Factory? = null,
        deadlineMillis: Long = DEADLINE_MS,
    ): SubscriptionContent = withTimeoutOrNull(timeMillis = deadlineMillis) {
        val factory = callFactory ?: withContext(context = Dispatchers.IO) { httpClient }
        suspendCancellableCoroutine { continuation ->
            val request = Request.Builder().url(source.toString()).build()
            val call = factory.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    continuation.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    continuation.resumeWith(runCatching {
                        response.use {
                            if (response.code != 200) throw IOException("Subscription download failed.")
                            SubscriptionContent(
                                text = response.readSubscriptionBody(),
                                subscription = SubscriptionDTO(
                                    url = source.toString(),
                                    expiresAt = parseExpiry(header = response.header("Subscription-Userinfo")),
                                    title = parseTitle(header = response.header("Profile-Title")),
                                ),
                            )
                        }
                    })
                }
            })
        }
    } ?: throw SocketTimeoutException("Subscription download deadline exceeded.")

    private fun Response.readSubscriptionBody(): String {
        val body = checkNotNull(body)
        require(body.contentLength() <= ImportParser.MAX_BYTES)
        return body.byteStream().use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(size = 8192)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                require(output.size() + read <= ImportParser.MAX_BYTES)
                output.write(buffer, 0, read)
            }
            output.toByteArray().decodeToString(throwOnInvalidSequence = true)
        }
    }
}
