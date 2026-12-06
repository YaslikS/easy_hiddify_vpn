package com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.ui.components.common.subscriptionRemainingLabel
import java.text.DateFormat
import java.util.Date

@Composable
internal fun SubscriptionExpiry(
    expiresAt: Long,
    now: Long,
) {
    if (expiresAt <= 0) {
        Text(text = stringResource(id = R.string.import_expiry_unknown), style = MaterialTheme.typography.bodySmall)
        return
    }
    Text(
        text = stringResource(
            R.string.import_expiry_date,
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(expiresAt * 1000)),
        ),
        style = MaterialTheme.typography.bodySmall,
    )
    Text(
        text = subscriptionRemainingLabel(expiresAt = expiresAt, now = now),
        style = MaterialTheme.typography.bodySmall,
    )
}
