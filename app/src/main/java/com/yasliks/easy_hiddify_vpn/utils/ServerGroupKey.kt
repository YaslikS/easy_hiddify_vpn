package com.yasliks.easy_hiddify_vpn.utils

import java.security.MessageDigest
import java.util.Base64

internal fun serverGroupKey(subscriptionUrl: String): String {
    if (subscriptionUrl.isEmpty()) return "manual"
    val digest = MessageDigest.getInstance("SHA-256").digest(subscriptionUrl.encodeToByteArray())
    return "subscription:${Base64.getUrlEncoder().withoutPadding().encodeToString(digest)}"
}
