package com.yasliks.easy_hiddify_vpn.feature.apps

import com.yas.database.repo.AppsRepo
import com.yasliks.business.apps.AppSelectionGate
import com.yasliks.business.apps.AppsRepository
import com.yasliks.business.apps.InstalledApp
import com.yasliks.easy_hiddify_vpn.utils.InstalledAppsSync
import com.yasliks.hiddify_library_lib.EasyHiddify
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

internal class AndroidAppsRepository @Inject constructor(
    appsRepo: AppsRepo,
    private val installedApps: InstalledAppsSync,
    private val gate: AppSelectionGate,
    hiddify: EasyHiddify,
) : AppsRepository {
    private val vpn = hiddify.state

    override val apps = appsRepo.getAllFlow().onStart {
        installedApps.awaitInitialSync()
    }.map { apps ->
        apps.map { app ->
            InstalledApp(
                id = app.id,
                packageName = app.packageName,
                name = app.name,
                isSelected = app.isSelected,
                iconPath = app.iconPath,
            )
        }.toImmutableList()
    }

    override val selectionLocked = combine(
        vpn.connected,
        vpn.connectionState,
    ) { connected, phase -> connected || phase.isTransitioning }.distinctUntilChanged()

    override fun isSelectionLocked(): Boolean = vpn.connected.value || vpn.connectionState.value.isTransitioning

    override suspend fun toggleApp(id: Int) = gate.update(isLocked = ::isSelectionLocked) {
        installedApps.toggleApp(id = id)
    }

    override suspend fun toggleAll() = gate.update(isLocked = ::isSelectionLocked) {
        installedApps.toggleAll()
    }
}
