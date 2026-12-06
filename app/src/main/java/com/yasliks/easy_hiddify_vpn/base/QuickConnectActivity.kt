package com.yasliks.easy_hiddify_vpn.base

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.prefs.AppPrefs
import com.yasliks.business.vpn.StartVpnResult
import com.yasliks.business.vpn.VpnConnection
import com.yasliks.easy_hiddify_vpn.ui.showVpnStartFeedback
import com.yasliks.easy_hiddify_vpn.utils.hasVpnStartPermissions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class QuickConnectActivity : ComponentActivity() {

    @Inject
    lateinit var vpn: VpnConnection

    private var handled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action != AppPrefs.RECEIVER_QUICK_CONNECT) finish()
    }

    override fun onPostResume() {
        super.onPostResume()
        if (handled || isFinishing) return
        handled = true
        lifecycleScope.launch {
            try {
                toggleVpn()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Log.e(TAG, "Failed to toggle VPN from the launcher shortcut", error)
            } finally {
                finish()
            }
        }
    }

    private suspend fun toggleVpn() {
        val status = vpn.currentStatus()
        if (status.phase.isTransitioning) return
        if (status.connected) {
            vpn.stop()
            return
        }
        if (!hasVpnStartPermissions()) {
            openMainActivity(extra = AppPrefs.SHOW_PERMISSION_DIALOG)
            return
        }
        when (val result = vpn.startLastServer(disconnectText = getString(R.string.push_button_text))) {
            StartVpnResult.NoServers -> openMainActivity(extra = AppPrefs.EMPTY_SERVER_DIALOG)
            else -> showVpnStartFeedback(result = result)
        }
    }

    private fun openMainActivity(extra: String) {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(extra, true)
            },
        )
    }

    private companion object {
        const val TAG = "QuickConnectActivity"
    }
}