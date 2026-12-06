package com.yasliks.easy_hiddify_vpn.utils

import android.content.Context
import android.widget.Toast
import androidx.datastore.core.DataStore
import com.yas.database.repo.ServerRepo
import com.yasliks.business.apps.AppSelectionGate
import com.yasliks.database.data.SettingsData
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.hiddify_library_lib.EasyHiddify
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Result of a request to start the VPN.
 */
sealed interface StartVpnResult {

    data object Requested : StartVpnResult

    data object NoServers : StartVpnResult

    data object NoSelectedApps : StartVpnResult

    data object Busy : StartVpnResult

    data object Failed : StartVpnResult
}

/**
 * Single entry point for starting the VPN.
 *
 * Every caller (main screen, quick settings tile, widget, quick connect) must use
 * this class so that server selection, selected apps and disconnect text are
 * resolved in one place.
 */
@Singleton
class VpnStarter @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val serverRepo: ServerRepo,
    private val installedApps: InstalledAppsSync,
    private val selectionGate: AppSelectionGate,
    private val settings: DataStore<SettingsData>,
) {
    private val startLock = Mutex()

    suspend fun startAutomatically(
        hiddify: EasyHiddify,
        disconnectText: String,
    ) {
        if (settings.data.first().autoStartVpn && !hiddify.state.connected.value) {
            startLastServer(
                hiddify = hiddify,
                disconnectText = disconnectText,
            )
        }
    }

    /**
     * Starts the VPN with the given server config.
     */
    suspend fun startServer(
        hiddify: EasyHiddify,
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
                    withContext(context = Dispatchers.Main) {
                        Toast.makeText(context, R.string.vpn_no_selected_apps, Toast.LENGTH_SHORT).show()
                    }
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

    fun stopVpn(hiddify: EasyHiddify) {
        try {
            hiddify.stopVpn()
        } catch (_: RuntimeException) {
            // The SDK publishes a failed state before propagating a dispatch failure.
        }
    }

    /**
     * Starts the VPN with the last used server, falling back to the first saved one.
     */
    suspend fun startLastServer(
        hiddify: EasyHiddify,
        disconnectText: String,
    ): StartVpnResult {
        val lastSuccessful = hiddify.state.getLastSuccessfulServerId()
            ?.let { serverRepo.getServer(id = it) }
        val server = lastSuccessful
            ?: serverRepo.getServer(id = settings.data.first().lastServerId)
            ?: serverRepo.getFirstServer()
            ?: return StartVpnResult.NoServers

        return startServer(
            hiddify = hiddify,
            config = server.config,
            serverName = server.name,
            serverId = server.id,
            disconnectText = disconnectText,
        )
    }
}
