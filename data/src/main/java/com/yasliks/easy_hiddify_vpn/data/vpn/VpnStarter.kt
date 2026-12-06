package com.yasliks.easy_hiddify_vpn.data.vpn

import androidx.datastore.core.DataStore
import com.yas.database.repo.ServerRepo
import com.yasliks.business.apps.AppSelectionGate
import com.yasliks.business.vpn.StartVpnResult
import com.yasliks.database.data.SettingsData
import com.yasliks.easy_hiddify_vpn.data.apps.InstalledAppsSync
import com.yasliks.hiddify_library_lib.EasyHiddify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single entry point for starting the VPN.
 *
 * Every caller (main screen, quick settings tile, widget, quick connect) must use
 * this class so that server selection, selected apps and disconnect text are
 * resolved in one place.
 */
@Singleton
internal class VpnStarter @Inject constructor(
    private val hiddify: EasyHiddify,
    private val serverRepo: ServerRepo,
    private val installedApps: InstalledAppsSync,
    private val selectionGate: AppSelectionGate,
    private val settings: DataStore<SettingsData>,
) {
    private val startLock = Mutex()

    suspend fun startAutomatically(disconnectText: String): StartVpnResult? {
        if (!settings.data.first().autoStartVpn || hiddify.state.connected.value) return null
        return startLastServer(disconnectText = disconnectText)
    }

    /**
     * Starts the VPN with the given server config.
     */
    suspend fun startServer(
        config: String,
        serverName: String,
        serverId: Int,
        disconnectText: String,
    ): StartVpnResult {
        if (!startLock.tryLock()) return StartVpnResult.Busy
        try {
            return selectionGate.withStableSelection {
                if (hiddify.state.connectionState.value.isTransitioning) return@withStableSelection StartVpnResult.Busy
                val selectedPackages = installedApps.selectedPackages()
                if (selectedPackages.isEmpty()) {
                    return@withStableSelection StartVpnResult.NoSelectedApps
                }
                try {
                    withContext(context = Dispatchers.IO) {
                        if (hiddify.state.connectionState.value.isTransitioning) {
                            return@withContext StartVpnResult.Busy
                        }
                        hiddify.startVpn(
                            configStr = config,
                            serverName = serverName,
                            serverId = serverId,
                            appsList = selectedPackages,
                            isEnabledApps = true,
                            disconnectText = disconnectText,
                        )
                        StartVpnResult.Requested
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: RuntimeException) {
                    StartVpnResult.Failed
                }
            }
        } finally {
            startLock.unlock()
        }
    }

    fun stopVpn() {
        try {
            hiddify.stopVpn()
        } catch (_: RuntimeException) {
            // The SDK publishes a failed state before propagating a dispatch failure.
        }
    }

    /**
     * Starts the VPN with the last used server, falling back to the first saved one.
     */
    suspend fun startLastServer(disconnectText: String): StartVpnResult {
        val lastSuccessful = hiddify.state.getLastSuccessfulServerId()
            ?.let { serverRepo.getServer(id = it) }
        val server = lastSuccessful
            ?: serverRepo.getServer(id = settings.data.first().lastServerId)
            ?: serverRepo.getFirstServer()
            ?: return StartVpnResult.NoServers

        return startServer(
            config = server.config,
            serverName = server.name,
            serverId = server.id,
            disconnectText = disconnectText,
        )
    }
}
