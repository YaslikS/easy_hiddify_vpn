package com.yasliks.easy_hiddify_vpn.ui.screens.settings.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.uikit.components.ScreenWrapper
import com.yasliks.easy_hiddify_vpn.uikit.theme.VpnTheme

@Composable
internal fun SettingsDetailLayout(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    sidebar: @Composable () -> Unit = {},
    content: @Composable (Modifier, Boolean) -> Unit,
) {
    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        ScreenWrapper(showTopBar = false) {
            Row(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                Column(
                    modifier = Modifier.weight(0.3f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DetailBackButton(onBack = onBack)
                        Text(
                            text = title,
                            modifier = Modifier.weight(1f),
                            style = VpnTheme.typography.sectionTitle,
                        )
                    }
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), content = actions)
                    sidebar()
                }
                content(
                    Modifier.weight(0.7f).fillMaxHeight(),
                    true,
                )
            }
        }
    } else {
        ScreenWrapper(
            title = title,
            navigationIcon = { DetailBackButton(onBack = onBack) },
            actions = actions,
        ) { padding ->
            content(
                Modifier.fillMaxSize().padding(padding),
                false,
            )
        }
    }
}

@Composable
private fun DetailBackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(id = R.string.cd_back),
        )
    }
}
