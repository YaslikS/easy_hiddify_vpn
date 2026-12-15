package com.yasliks.easy_hiddify_vpn.data.vpn

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.net.VpnService
import android.os.Bundle
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.ResultReceiver
import com.yasliks.business.apps.AppRoutingMode
import com.yasliks.business.vpn.ConnectionPhase
import com.yasliks.business.vpn.StartVpnResult
import com.yasliks.business.vpn.VpnStatus
import com.yasliks.singbox.SingBoxVpnService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class SingBoxConnection @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val idle = VpnStatus(
        connected = false,
        phase = ConnectionPhase.DISCONNECTED,
        activeServerId = null,
        activeServerName = "",
    )
    private val state = MutableStateFlow(idle)
    val status = state.asStateFlow()
    val active: Boolean
        get() = status.value.connected || status.value.phase.isTransitioning
    private val handler = Handler(Looper.getMainLooper())
    private var session: Session? = null

    @Synchronized
    fun start(
        config: String,
        serverName: String,
        serverId: Int,
        mode: AppRoutingMode,
        packages: List<String>,
    ): StartVpnResult {
        if (active) return StartVpnResult.Busy
        val uri = Uri.parse(config.trim())
        if (uri.scheme != "vless" || uri.getQueryParameter("security") != "reality" ||
            uri.getQueryParameter("type") !in setOf(null, "tcp") || VpnService.prepare(context) != null
        ) return StartVpnResult.Failed

        val current = Session()
        session = current
        state.value = idle.copy(
            phase = ConnectionPhase.CONNECTING,
            activeServerId = serverId,
            activeServerName = serverName,
        )
        return try {
            context.startForegroundService(serviceIntent().apply {
                putExtra(SingBoxVpnService.PROFILE, config)
                putExtra(SingBoxVpnService.RECEIVER, current.receiver)
                putExtras(Bundle().apply { putBinder(SingBoxVpnService.CLIENT, current.token) })
                putStringArrayListExtra(SingBoxVpnService.PACKAGES, ArrayList(packages))
                putExtra(SingBoxVpnService.BYPASS, mode == AppRoutingMode.BYPASS_SELECTED)
            })
            monitor(current = current)
            handler.postDelayed(current.deadline, START_TIMEOUT_MS)
            StartVpnResult.Requested
        } catch (_: RuntimeException) {
            complete(current = current, phase = ConnectionPhase.FAILED)
            StartVpnResult.Failed
        }
    }

    @Synchronized
    fun stop() {
        val current = session ?: return
        state.value = state.value.copy(
            connected = false,
            phase = ConnectionPhase.DISCONNECTING,
        )
        handler.removeCallbacks(current.deadline)
        handler.postDelayed(current.deadline, START_TIMEOUT_MS)
        current.commands?.let { sendStop(current = current, commands = it) }
    }

    private fun serviceIntent() = Intent(context, SingBoxVpnService::class.java)

    private fun sendStop(
        current: Session,
        commands: Messenger,
    ) {
        try {
            commands.send(Message.obtain().apply { what = SingBoxVpnService.REQUEST_STOP })
        } catch (_: android.os.RemoteException) {
            complete(current = current, phase = ConnectionPhase.FAILED)
        }
    }

    private fun monitor(current: Session) {
        if (current.bound) return
        current.bound = runCatching {
            context.bindService(
                serviceIntent().setAction(SingBoxVpnService.MONITOR),
                current,
                0,
            )
        }.getOrDefault(false)
    }

    @Synchronized
    private fun handleResult(
        current: Session,
        result: Int,
    ) {
        if (session !== current) return
        when (result) {
            SingBoxVpnService.CONNECTED -> {
                monitor(current = current)
                if (state.value.phase != ConnectionPhase.CONNECTING) return
                handler.removeCallbacks(current.deadline)
                state.value = state.value.copy(
                    connected = true,
                    phase = ConnectionPhase.CONNECTED,
                )
            }
            SingBoxVpnService.STOPPED -> complete(current = current, phase = ConnectionPhase.DISCONNECTED)
            SingBoxVpnService.FAILED -> complete(current = current, phase = ConnectionPhase.FAILED)
        }
    }

    @Synchronized
    private fun complete(
        current: Session,
        phase: ConnectionPhase,
    ) {
        if (session !== current) return
        session = null
        handler.removeCallbacks(current.deadline)
        if (current.bound) context.unbindService(current)
        state.value = idle.copy(phase = phase)
    }

    private inner class Session : ServiceConnection {
        val token = Binder()
        var bound = false
        var commands: Messenger? = null
        val deadline = Runnable {
            synchronized(this@SingBoxConnection) {
                if (session === this) {
                    context.stopService(serviceIntent())
                    complete(current = this, phase = ConnectionPhase.FAILED)
                }
            }
        }
        val receiver = object : ResultReceiver(handler) {
            override fun onReceiveResult(resultCode: Int, resultData: Bundle?) {
                handleResult(current = this@Session, result = resultCode)
            }
        }

        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            synchronized(this@SingBoxConnection) {
                if (session !== this) return
                val messenger = Messenger(service)
                commands = messenger
                if (state.value.phase == ConnectionPhase.DISCONNECTING) {
                    sendStop(current = this, commands = messenger)
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName) =
            complete(current = this, phase = ConnectionPhase.FAILED)

        override fun onBindingDied(name: ComponentName) =
            complete(current = this, phase = ConnectionPhase.FAILED)
    }

    private companion object {
        const val START_TIMEOUT_MS = 15_000L
    }
}
