package com.yasliks.easy_hiddify_vpn.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.yasliks.business.subscriptions.domain.ImportKind
import com.yasliks.business.subscriptions.domain.ImportRequest
import com.yasliks.easy_hiddify_vpn.ui.screens.apps.AppsRoute
import com.yasliks.easy_hiddify_vpn.ui.screens.logs.LogRoute
import com.yasliks.easy_hiddify_vpn.ui.screens.main.MainRoute
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.SettingsRoute
import com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.ImportViewModel
import com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.model.ImportEvent
import com.yasliks.business.vpn.VpnLogEntry
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

@Composable
internal fun AppNavHost(
    navController: NavHostController,
    importViewModel: ImportViewModel,
    logs: Flow<ImmutableList<VpnLogEntry>>,
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Main,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        composable<AppRoute.Main> {
            MainRoute(
                serverViewModel = hiltViewModel(),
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
        composable<AppRoute.Apps> {
            AppsRoute(viewModel = hiltViewModel())
        }
        navigation<AppRoute.SettingsGraph>(startDestination = AppRoute.Settings) {
            composable<AppRoute.Settings> {
                SettingsRoute(
                    viewModel = hiltViewModel(),
                    onOpenLogs = {
                        navController.navigate(route = AppRoute.Logs) {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable<AppRoute.Logs> {
                LogRoute(
                    logs = logs,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
