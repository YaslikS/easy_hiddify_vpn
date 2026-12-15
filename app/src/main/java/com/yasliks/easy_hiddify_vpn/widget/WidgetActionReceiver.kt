package com.yasliks.easy_hiddify_vpn.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.yasliks.business.vpn.QuickConnect
import com.yasliks.business.vpn.QuickConnectResult
import com.yasliks.easy_hiddify_vpn.base.MainActivity
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.prefs.AppPrefs
import com.yasliks.business.vpn.StartVpnResult
import com.yasliks.easy_hiddify_vpn.ui.showVpnStartFeedback
import com.yasliks.easy_hiddify_vpn.utils.hasVpnStartPermissions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class WidgetActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var quickConnect: QuickConnect

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AppPrefs.RECEIVER_TOGGLE_VPN) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Main.immediate).launch {
            try {
                when (val action = quickConnect(
                    disconnectText = context.getString(R.string.push_button_text),
                    hasPermissions = {
                        context.hasVpnStartPermissions(requiresVpnPermission = quickConnect.requiresVpnPermission())
                    },
                )) {
                    QuickConnectResult.PermissionRequired -> openMainActivity(
                        context = context,
                        extra = AppPrefs.SHOW_PERMISSION_DIALOG,
                    )
                    is QuickConnectResult.StartAttempt -> {
                        if (action.result == StartVpnResult.NoServers) {
                            openMainActivity(
                                context = context,
                                extra = AppPrefs.EMPTY_SERVER_DIALOG,
                            )
                        } else {
                            context.showVpnStartFeedback(result = action.result)
                        }
                    }
                    QuickConnectResult.Ignored, QuickConnectResult.StopRequested -> Unit
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start VPN from widget", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun openMainActivity(context: Context, extra: String) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(extra, true)
        }
        context.startActivity(launchIntent)
    }

    private companion object {
        const val TAG = "WidgetActionReceiver"
    }
}
