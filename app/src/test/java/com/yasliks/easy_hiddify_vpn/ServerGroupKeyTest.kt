package com.yasliks.easy_hiddify_vpn

import com.yasliks.easy_hiddify_vpn.utils.serverGroupKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ServerGroupKeyTest {
    @Test
    fun groupKeysAreIndependentAndDoNotExposeSubscriptionUrl() {
        val url = "https://example.org/sub?token=private-test-token"
        val key = serverGroupKey(subscriptionUrl = url)

        assertEquals(key, serverGroupKey(subscriptionUrl = url))
        assertNotEquals(key, serverGroupKey(subscriptionUrl = ""))
        assertNotEquals(key, serverGroupKey(subscriptionUrl = "https://example.org/other"))
        assertFalse(key.contains(other = "private-test-token"))
    }
}
