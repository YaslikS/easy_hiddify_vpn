package com.yasliks.easy_hiddify_vpn.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.extensions.SystemBarsManager
import com.yasliks.business.subscriptions.domain.ImportKind
import com.yasliks.business.subscriptions.domain.ImportRequest
import com.yasliks.easy_hiddify_vpn.ui.components.base.AppRoute
import com.yasliks.easy_hiddify_vpn.ui.components.base.AppScaffold
import com.yasliks.easy_hiddify_vpn.ui.components.common.InfoDialog
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.AppsRoute
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.AppsViewModel
import com.yasliks.easy_hiddify_vpn.ui.screens.logs.LogRoute
import com.yasliks.easy_hiddify_vpn.ui.screens.main.MainRoute
import com.yasliks.easy_hiddify_vpn.ui.screens.main.ServerViewModel
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.SettingsRoute
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.SettingsViewModel
import com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.ImportRoute
import com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.ImportViewModel
import com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.model.ImportEvent
import com.yasliks.easy_hiddify_vpn.ui.theme.EasyHiddifyVpnTheme
import com.yasliks.easy_hiddify_vpn.vm.AppViewModel
import com.yasliks.hiddify_library_lib.EasyHiddify

@Composable
internal fun AppContent(
    hiddify: EasyHiddify,
    appViewModel: AppViewModel,
    importViewModel: ImportViewModel,
) {
    val state by appViewModel.state.collectAsStateWithLifecycle()

    SystemBarsManager(
        isMainScreen = state.currentRoute == AppRoute.Main,
        isConnected = state.isConnected,
    )
    EasyHiddifyVpnTheme(isConnected = state.isConnected) {
        ImportRoute(viewModel = importViewModel)
        if (state.showPermissionDialog) {
            InfoDialog(
                title = stringResource(id = R.string.permission_dialog_title),
                message = stringResource(id = R.string.permission_dialog_desc),
                onDismiss = { appViewModel.setShowPermissionDialog(show = false) },
            )
        }
        if (state.showEmptyServerDialog) {
            InfoDialog(
                title = stringResource(id = R.string.empty_server_dialog_title),
                message = stringResource(id = R.string.empty_server_dialog_desc),
                onDismiss = { appViewModel.setShowEmptyServerDialog(show = false) },
            )
        }

        AppScaffold(
            currentRoute = state.currentRoute,
            isConnected = state.isConnected,
            onNavigate = appViewModel::navigateTo,
        ) {
            when (state.currentRoute) {
                AppRoute.Main -> {
                    MainRoute(
                        serverViewModel = viewModel<ServerViewModel>(),
                        onImportClick = {
                            importViewModel.onEvent(
                                event = ImportEvent.Open(
                                    request = ImportRequest(
                                        input = "",
                                        kind = ImportKind.AUTO,
                                    ),
                                ),
                            )
                        },
                        onRefreshSubscription = { url ->
                            importViewModel.onEvent(event = ImportEvent.Refresh(url = url))
                        },
                        onDeleteSubscription = { url ->
                            importViewModel.onEvent(event = ImportEvent.DeleteFromMain(url = url))
                        },
                    )
                }
                AppRoute.Apps -> AppsRoute(
                    viewModel = viewModel<AppsViewModel>(),
                )
                AppRoute.Settings -> SettingsRoute(
                    viewModel = viewModel<SettingsViewModel>(),
                    onOpenLogs = { appViewModel.navigateTo(route = AppRoute.Logs) },
                )
                AppRoute.Logs -> {
                    val onBack: () -> Unit = remember(appViewModel) {
                        { appViewModel.navigateTo(route = AppRoute.Settings) }
                    }
                    LogRoute(
                        logs = hiddify.logger.logs,
                        onBack = onBack,
                    )
                }
            }
        }
    }
}
