package com.yasliks.easy_hiddify_vpn.data.servers

import com.yasliks.database.data.SettingsData
import org.junit.Assert.assertEquals
import org.junit.Test

class ServerGroupSettingsTest {
    @Test
    fun restoresCollapsedGroupsWithoutChangingOtherSettings() {
        val manual = "manual"
        val subscription = "subscription:test-key"
        val settings = SettingsData.newBuilder().setLastServerId(42).setAutoStartVpn(true).build()
        val changed = settings.withToggledServerGroup(key = manual).withToggledServerGroup(key = subscription)
        val restored = SettingsData.parseFrom(changed.toByteArray())

        assertEquals(changed, restored)
        assertEquals(
            listOf(element = subscription),
            restored.withToggledServerGroup(key = manual).collapsedServerGroupKeysList,
        )
        assertEquals(42, restored.lastServerId)
        assertEquals(true, restored.autoStartVpn)
    }
}
