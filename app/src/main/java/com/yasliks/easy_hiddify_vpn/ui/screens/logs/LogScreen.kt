package com.yasliks.easy_hiddify_vpn.ui.screens.logs

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.ui.components.base.ScreenWrapper
import com.yasliks.easy_hiddify_vpn.ui.components.base.TopBar
import com.yasliks.easy_hiddify_vpn.ui.screens.logs.components.LogsTerminalSection
import com.yasliks.easy_hiddify_vpn.ui.screens.logs.components.ShareLogsButton
import com.yasliks.easy_hiddify_vpn.ui.screens.logs.model.LogEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.logs.model.LogUiState
import com.yasliks.hiddify_library_lib.model.LogItem
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
internal fun LogRoute(
    logs: StateFlow<List<LogItem>>,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val entries by logs.collectAsStateWithLifecycle()

    @SuppressLint("LocalContextGetResourceValueCall")
    val shareLogsAction: () -> Unit = remember(context, clipboard, scope) {
        {
            val currentLogs = entries
            if (currentLogs.isNotEmpty()) {
                scope.launch {
                    clipboard.setClipEntry(
                        clipEntry = ClipEntry(
                            ClipData.newPlainText(
                                context.getString(R.string.logs_clip_label),
                                currentLogs.joinToString(separator = "\n") { it.message },
                            )
                        ),
                    )
                    Toast.makeText(context, context.getString(R.string.logs_copied), Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, context.getString(R.string.logs_empty), Toast.LENGTH_SHORT).show()
            }
        }
    }

    BackHandler(onBack = onBack)
    LogContent(
        state = remember(entries) { LogUiState(entries = entries.toImmutableList()) },
        onEvent = { event ->
            when (event) {
                LogEvent.BACK -> onBack()
                LogEvent.COPY -> shareLogsAction()
            }
        },
    )
}

@Composable
private fun LogContent(
    state: LogUiState,
    onEvent: (LogEvent) -> Unit,
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (state.entries.size - 1).coerceAtLeast(0)
    )

    val launchState = remember { object { var isInitial = true } }

    val isNearBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty() || layoutInfo.totalItemsCount == 0) {
                true
            } else {
                val lastVisibleIndex = visibleItems.last().index
                lastVisibleIndex >= layoutInfo.totalItemsCount - 4
            }
        }
    }

    LaunchedEffect(state.entries.lastOrNull()?.id) {
        if (state.entries.isNotEmpty()) {
            if (launchState.isInitial) {
                launchState.isInitial = false
                listState.scrollToItem(state.entries.size)
            } else if (isNearBottom) {
                listState.animateScrollToItem(state.entries.size)
            }
        }
    }

    val currentOnEvent by rememberUpdatedState(newValue = onEvent)
    val navIcon: @Composable () -> Unit = remember {
        {
            IconButton(onClick = { currentOnEvent(LogEvent.BACK) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back)
                )
            }
        }
    }

    ScreenWrapper(
        title = stringResource(R.string.logs_title, state.entries.size),
        showTopBar = !isLandscape,
        navigationIcon = navIcon,
        actions = {
            ShareLogsButton(
                onClick = { onEvent(LogEvent.COPY) },
                modifier = Modifier.padding(end = 16.dp)
            )
        }
    ) { innerPadding ->
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(0.3f)
                        .fillMaxHeight()
                ) {
                    TopBar(
                        title = stringResource(R.string.logs_title, state.entries.size),
                        navigationIcon = navIcon
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ShareLogsButton(
                        onClick = { onEvent(LogEvent.COPY) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                }

                LogsTerminalSection(
                    logs = state.entries,
                    listState = listState,
                    modifier = Modifier
                        .weight(0.7f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
                )
            }
        } else {
            LogsTerminalSection(
                logs = state.entries,
                listState = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding() + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 16.dp
                    )
            )
        }
    }
}
