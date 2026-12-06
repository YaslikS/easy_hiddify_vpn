package com.yasliks.easy_hiddify_vpn.ui.screens.main.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.uikit.theme.VpnTheme

@Composable
fun TrafficCard(
    title: String,
    speed: String,
    total: String,
    icon: ImageVector,
    iconTint: Color,
    isConnected: Boolean,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isConnected) VpnTheme.colors.onConnectedSurface.copy(alpha = 0.14f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        animationSpec = tween(durationMillis = 1000),
        label = "bgColor",
    )
    val textColor by animateColorAsState(
        targetValue = if (isConnected) VpnTheme.colors.onConnectedSurface else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 1000),
        label = "textColor",
    )
    val titleColor by animateColorAsState(
        targetValue = if (isConnected) VpnTheme.colors.onConnectedSurface.copy(alpha = 0.9f)
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 1000),
        label = "titleColor",
    )
    val currentIconTint by animateColorAsState(
        targetValue = if (isConnected) VpnTheme.colors.onConnectedSurface else iconTint,
        animationSpec = tween(durationMillis = 1000),
        label = "iconTint",
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = vpnPanelBorder(isConnected = isConnected),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = currentIconTint,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    style = VpnTheme.typography.caption,
                    color = titleColor,
                )
            }

            Text(
                text = speed,
                style = VpnTheme.typography.itemTitle,

                modifier = Modifier.padding(top = 4.dp, bottom = 1.dp),
                color = textColor,
            )

            Text(
                text = stringResource(R.string.total, total),
                style = VpnTheme.typography.captionCompact,
                color = titleColor,
            )
        }
    }
}
