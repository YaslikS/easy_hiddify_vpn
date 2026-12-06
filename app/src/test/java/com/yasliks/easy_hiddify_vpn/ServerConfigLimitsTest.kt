package com.yasliks.easy_hiddify_vpn

import com.yasliks.easy_hiddify_vpn.utils.ServerConfigLimits
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerConfigLimitsTest {
    @Test
    fun largeConfigurationCanFitDatabaseWithoutFittingClipboard() {
        val config = "a".repeat(n = 1_400_000)
        assertTrue(ServerConfigLimits.fitsDatabase(
            name = "Server",
            config = config,
        ))
        assertFalse(ServerConfigLimits.fitsClipboard(config = config))
        assertFalse(ServerConfigLimits.fitsDatabase(
            name = "Server",
            config = "\u20AC".repeat(n = 500_000),
        ))
    }
}
