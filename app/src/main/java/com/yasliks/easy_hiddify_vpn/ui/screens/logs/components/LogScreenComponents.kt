package com.yasliks.easy_hiddify_vpn.ui.screens.logs.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.uikit.theme.VpnTheme
import com.yasliks.business.vpn.VpnLogEntry
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun ShareLogsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.share_logs), style = VpnTheme.typography.captionCompact)
    }
}

@Composable
internal fun LogsTerminalSection(
    logs: ImmutableList<VpnLogEntry>,
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = VpnTheme.colors.terminalSurface,
        shape = RoundedCornerShape(20.dp)
    ) {
        SelectionContainer {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp)
            ) {
                items(items = logs, key = { it.id }) { entry ->
                    LogEntryRow(entry = entry)
                }

                item(key = "bottom_anchor") {
                    Spacer(modifier = Modifier.height(1.dp))
                }
            }
        }
    }
}

@Composable
private fun LogEntryRow(entry: VpnLogEntry) {
    Text(
        text = entry.message,
        color = when (entry.severity) {
            VpnLogEntry.Severity.ERROR -> VpnTheme.colors.terminalError
            VpnLogEntry.Severity.WARNING -> VpnTheme.colors.terminalWarning
            VpnLogEntry.Severity.INFO -> VpnTheme.colors.terminalText
        },
        style = VpnTheme.typography.terminal,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}
