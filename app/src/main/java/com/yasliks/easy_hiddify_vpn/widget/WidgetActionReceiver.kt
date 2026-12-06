package com.yasliks.easy_hiddify_vpn.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.yasliks.easy_hiddify_vpn.base.MainActivity
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.prefs.AppPrefs
import com.yasliks.business.vpn.StartVpnResult
import com.yasliks.business.vpn.VpnConnection
import com.yasliks.easy_hiddify_vpn.ui.showVpnStartFeedback
import com.yasliks.easy_hiddify_vpn.utils.hasVpnStartPermissions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class WidgetActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var vpn: VpnConnection

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AppPrefs.RECEIVER_TOGGLE_VPN) return
        val status = vpn.currentStatus()
        if (status.phase.isTransitioning) return

        if (status.connected) {
            vpn.stop()
            return
        }

        if (!context.hasVpnStartPermissions()) {
            openMainActivity(context, AppPrefs.SHOW_PERMISSION_DIALOG)
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val result = vpn.startLastServer(disconnectText = context.getString(R.string.push_button_text))
                if (result is StartVpnResult.NoServers) {
                    withContext(Dispatchers.Main) {
                        openMainActivity(context, AppPrefs.EMPTY_SERVER_DIALOG)
                    }
                } else {
                    context.showVpnStartFeedback(result = result)
                }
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
