package com.yasliks.easy_hiddify_vpn.data.vpn

import android.content.Context
import android.os.Build
import android.os.Process
import com.yasliks.business.settings.VpnCore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class VpnCorePreference @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val preferences = context.getSharedPreferences("vpn_core", Context.MODE_PRIVATE)
    val singBoxAvailable = Process.is64Bit() && "arm64-v8a" in Build.SUPPORTED_64_BIT_ABIS
    private val selected = MutableStateFlow(
        if (singBoxAvailable && preferences.getBoolean("sing_box", false)) VpnCore.SING_BOX else VpnCore.HIDDIFY,
    )
    val core = selected.asStateFlow()

    fun set(core: VpnCore) {
        if (core.isSingBox && !singBoxAvailable) return
        preferences.edit().putBoolean("sing_box", core.isSingBox).apply()
        selected.value = core
    }
}
