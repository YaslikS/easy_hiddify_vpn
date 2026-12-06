package com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.business.servers.SavedServer
import com.yasliks.business.subscriptions.domain.SubscriptionTitle
import com.yasliks.easy_hiddify_vpn.uikit.components.DeleteConfirmationDialog
import com.yasliks.easy_hiddify_vpn.ui.components.common.ServerItem
import com.yasliks.easy_hiddify_vpn.uikit.components.dividedItems
import com.yasliks.easy_hiddify_vpn.uikit.components.listPanel
import com.yasliks.easy_hiddify_vpn.uikit.components.listPanelColor
import com.yasliks.easy_hiddify_vpn.ui.components.common.rememberSubscriptionTime
import com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.components.SubscriptionExpiry
import com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.model.ImportError
import com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.model.ImportEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.model.ImportUiState
import com.yasliks.easy_hiddify_vpn.uikit.theme.VpnTheme

@Composable
internal fun ImportRoute(viewModel: ImportViewModel) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(viewModel, lifecycle, context) {
        lifecycle.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
            viewModel.deleteFailures.collect {
                Toast.makeText(
                    context,
                    R.string.subscription_delete_failed,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    ImportSheet(
        state = state,
        onEvent = viewModel::onEvent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImportSheet(
    state: ImportUiState,
    onEvent: (ImportEvent) -> Unit,
) {
    if (state.draft == null) return
    val currentState by rememberUpdatedState(newValue = state)
    val focusManager = LocalFocusManager.current
    var pendingDeletion by rememberSaveable { mutableStateOf<String?>(null) }
    val now by rememberSubscriptionTime()

    ModalBottomSheet(
        onDismissRequest = { onEvent(ImportEvent.Close) },
        sheetGesturesEnabled = state.draft.preview == null && state.subscriptions.isEmpty() && !state.draft.busy,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = { currentState.draft?.busy != true || it != SheetValue.Hidden },
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(0.9f).imePadding().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(id = R.string.import_servers),
                style = VpnTheme.typography.screenTitle,
            )
            if (state.draft.preview == null) {
                OutlinedTextField(
                    value = state.draft.request.input,
                    onValueChange = { onEvent(ImportEvent.EditInput(input = it)) },
                    label = { Text(text = stringResource(id = R.string.import_input)) },
                    enabled = !state.draft.busy,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(text = stringResource(R.string.import_summary, state.draft.preview.servers.size, state.draft.preview.skipped))
                state.draft.preview.subscription?.let {
                    SubscriptionExpiry(
                        expiresAt = it.expiresAtNotNull,
                        now = now,
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .listPanel(color = MaterialTheme.colorScheme.listPanelColor),
            ) {
                if (state.draft.preview != null) {
                    dividedItems(
                        items = state.draft.preview.servers,
                        key = { it.config },
                    ) { server ->
                        ServerItem(
                            server = SavedServer(
                                name = server.name,
                                config = server.config,
                            ),
                        )
                    }
                } else if (state.subscriptions.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(id = R.string.import_subscriptions),
                            modifier = Modifier.padding(all = 12.dp),
                            style = VpnTheme.typography.sectionTitle,
                        )
                    }
                    dividedItems(
                        items = state.subscriptions,
                        key = { it.url },
                    ) { subscription ->
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                            Text(
                                text = subscription.titleNotNull.takeIf { it.isNotEmpty() }
                                    ?: SubscriptionTitle.fromUrl(url = subscription.url)
                                    ?: stringResource(id = R.string.servers_subscription),
                                maxLines = 2,
                            )
                            SubscriptionExpiry(
                                expiresAt = subscription.expiresAtNotNull,
                                now = now,
                            )
                            Row {
                                TextButton(
                                    onClick = {
                                        focusManager.clearFocus()
                                        onEvent(ImportEvent.Refresh(url = subscription.url))
                                    },
                                    enabled = !state.draft.busy,
                                ) { Text(text = stringResource(id = R.string.import_refresh)) }
                                TextButton(
                                    onClick = { pendingDeletion = subscription.url },
                                    enabled = !state.draft.busy,
                                ) { Text(text = stringResource(id = R.string.delete)) }
                            }
                        }
                    }
                }
            }
            if (state.draft.busy) Text(text = stringResource(id = R.string.import_working))
            if (state.draft.error != ImportError.NONE) {
                Text(
                    text = stringResource(
                        id = if (state.draft.error == ImportError.TIMEOUT) R.string.import_timeout else R.string.import_error,
                    ),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = {
                        onEvent(if (state.draft.canCancel) ImportEvent.CancelPreview else ImportEvent.Close)
                    },
                    enabled = !state.draft.busy || state.draft.canCancel,
                ) {
                    Text(text = stringResource(id = if (state.draft.canCancel) R.string.cancel else R.string.import_close))
                }
                TextButton(
                    onClick = {
                        focusManager.clearFocus()
                        onEvent(if (state.draft.preview == null) ImportEvent.Preview else ImportEvent.Save)
                    },
                    enabled = !state.draft.busy && state.draft.request.input.isNotBlank(),
                ) {
                    Text(text = stringResource(id = if (state.draft.preview == null) R.string.import_preview else R.string.save))
                }
            }
        }
    }

    pendingDeletion?.let { url ->
        DeleteConfirmationDialog(
            title = stringResource(id = R.string.import_delete_subscription),
            message = stringResource(id = R.string.import_delete_subscription_message),
            onDismiss = { pendingDeletion = null },
            onConfirm = {
                pendingDeletion = null
                onEvent(ImportEvent.Delete(url = url))
            },
        )
    }
}
