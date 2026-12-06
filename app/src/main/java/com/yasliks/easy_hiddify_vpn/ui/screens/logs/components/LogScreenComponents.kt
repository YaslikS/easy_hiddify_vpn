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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.hiddify_library_lib.model.LogItem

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
        Text(stringResource(R.string.share_logs), fontSize = 11.sp)
    }
}

@Composable
internal fun LogsTerminalSection(
    logs: List<LogItem>,
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0xFF1E1E1E),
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
private fun LogEntryRow(entry: LogItem) {
    val textColor = remember(entry.level) {
        when (entry.level) {
            4 -> Color(0xFFFF5252)
            3 -> Color(0xFFFFD740)
            else -> Color.LightGray
        }
    }

    Text(
        text = entry.message,
        color = textColor,
        fontSize = 10.sp,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}
