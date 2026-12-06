package com.yasliks.business.subscriptions.domain

import java.net.URI
import java.util.Base64

object SubscriptionTitle {
    fun parse(header: String?): String? {
        val value = header?.trim()?.takeIf { it.isNotEmpty() && it.length <= 1024 } ?: return null
        val title = if (value.startsWith(prefix = "base64:", ignoreCase = true)) {
            val encoded = value.substringAfter(delimiter = ':').trim()
            sequenceOf(Base64.getDecoder(), Base64.getUrlDecoder()).firstNotNullOfOrNull { decoder ->
                runCatching { decoder.decode(encoded).decodeToString(throwOnInvalidSequence = true) }.getOrNull()
            } ?: return null
        } else {
            value
        }
        return title.filterNot { it.isISOControl() }.trim().take(n = 120).takeIf { it.isNotEmpty() }
    }

    fun fromUrl(url: String): String? {
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        return uri.path?.substringAfterLast(delimiter = '/')?.takeIf {
            it.endsWith(suffix = ".txt", ignoreCase = true)
        }?.dropLast(n = 4)?.let { parse(header = it) } ?: uri.host
    }
}
