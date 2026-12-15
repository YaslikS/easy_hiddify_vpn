package com.yasliks.easy_hiddify_vpn.data.apps

import com.yasliks.business.apps.AppRoutingMode
import com.yasliks.database.data.SettingsData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppRoutingPreferencesTest {
    @Test
    fun keepsTheOldAllowlistModeWhenRoutingFieldsAreAbsent() {
        val existing = SettingsData.newBuilder().setLastServerId(42).build()
        val restored = SettingsData.parseFrom(existing.toByteArray())

        assertEquals(AppRoutingMode.ONLY_SELECTED, restored.routingMode())
        assertEquals(42, restored.lastServerId)
        assertTrue(restored.bypassedAppPackagesList.isEmpty())
    }

    @Test
    fun switchingToAllAppsAndBackKeepsExplicitBypassSelection() {
        val bypassed = SettingsData.newBuilder()
            .setAppRoutingMode(AppRoutingMode.BYPASS_SELECTED.toStoredMode())
            .addBypassedAppPackages("example.excluded")
            .build()
        val allApps = bypassed.toBuilder().setAppRoutingMode(AppRoutingMode.ALL.toStoredMode()).build()
        val restored = SettingsData.parseFrom(allApps.toByteArray())
            .toBuilder().setAppRoutingMode(AppRoutingMode.BYPASS_SELECTED.toStoredMode()).build()

        assertEquals(AppRoutingMode.ALL, allApps.routingMode())
        assertEquals(AppRoutingMode.BYPASS_SELECTED, restored.routingMode())
        assertEquals(listOf(element = "example.excluded"), restored.bypassedAppPackagesList)
    }
}
