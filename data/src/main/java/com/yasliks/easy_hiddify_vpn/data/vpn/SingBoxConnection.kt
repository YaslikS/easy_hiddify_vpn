package com.yasliks.easy_hiddify_vpn.data.vpn

import android.content.Context
import com.yasliks.business.apps.AppRoutingMode
import com.yasliks.business.vpn.ConnectionPhase
import com.yasliks.business.vpn.StartVpnResult
import com.yasliks.business.vpn.VpnStatus
import com.yasliks.singbox.SingBox
import com.yasliks.singbox.SingBoxStartResult
import com.yasliks.singbox.SingBoxState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class SingBoxConnection @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val sdk = SingBox.getInstance(context = context)

    @Volatile
    private var server: Pair<Int, String>? = null

    val active: Boolean get() = sdk.state.value.isActive
    val status = sdk.state.map { it.toVpnStatus() }

    fun currentStatus(): VpnStatus = sdk.state.value.toVpnStatus()

    @Synchronized
    fun start(
        config: String,
        serverName: String,
        serverId: Int,
        mode: AppRoutingMode,
        packages: List<String>,
    ): StartVpnResult {
        if (active) return StartVpnResult.Busy
        server = serverId to serverName
        return when (sdk.startVpn(
            profile = config,
            allowedPackages = if (mode == AppRoutingMode.ONLY_SELECTED) packages else emptyList(),
            disallowedPackages = if (mode == AppRoutingMode.BYPASS_SELECTED) packages else emptyList(),
        )) {
            SingBoxStartResult.REQUESTED -> StartVpnResult.Requested
            SingBoxStartResult.BUSY -> StartVpnResult.Busy
            SingBoxStartResult.UNSUPPORTED_DEVICE,
            SingBoxStartResult.PERMISSION_REQUIRED,
            SingBoxStartResult.INVALID_PROFILE,
            SingBoxStartResult.INVALID_APP_ROUTING,
            SingBoxStartResult.FAILED -> StartVpnResult.Failed
        }
    }

    fun stop() = sdk.stopVpn()

    private fun SingBoxState.toVpnStatus(): VpnStatus {
        val activeServer = server.takeIf { isActive }
        return VpnStatus(
            connected = this == SingBoxState.CONNECTED,
            phase = when (this) {
                SingBoxState.DISCONNECTED -> ConnectionPhase.DISCONNECTED
                SingBoxState.CONNECTING -> ConnectionPhase.CONNECTING
                SingBoxState.CONNECTED -> ConnectionPhase.CONNECTED
                SingBoxState.DISCONNECTING -> ConnectionPhase.DISCONNECTING
                SingBoxState.FAILED -> ConnectionPhase.FAILED
            },
            activeServerId = activeServer?.first,
            activeServerName = activeServer?.second.orEmpty(),
        )
    }
}
