package com.yasliks.easy_hiddify_vpn.ui

import android.content.Context
import android.widget.Toast
import com.yasliks.business.vpn.StartVpnResult
import com.yasliks.easy_hiddify_vpn.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal suspend fun Context.showVpnStartFeedback(result: StartVpnResult?) {
    if (result != StartVpnResult.NoSelectedApps) return
    withContext(context = Dispatchers.Main.immediate) {
        Toast.makeText(applicationContext, R.string.vpn_no_selected_apps, Toast.LENGTH_SHORT).show()
    }
}
