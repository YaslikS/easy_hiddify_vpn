package com.yasliks.easy_hiddify_vpn.ui.screens.settings.components

import com.yasliks.easy_hiddify_vpn.uikit.components.ItemsGroup
import com.yasliks.easy_hiddify_vpn.uikit.components.SettingSwitchItem
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yasliks.business.settings.VpnSwitch
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.uikit.components.BaseHorizontalDivider
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.model.LanCredentialsState
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.model.SettingsEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.settings.model.SettingsUiState
import com.yasliks.easy_hiddify_vpn.uikit.theme.VpnTheme
import com.yasliks.hiddify_library_lib.utils.DnsServerAddress
import kotlinx.collections.immutable.persistentListOf

private val logLevels = persistentListOf("trace", "debug", "info", "warn", "error", "fatal")
private val MTU_RANGE = 576..9000

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsListContent(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onOpenLogs: () -> Unit,
    isLandscapeMode: Boolean,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    var dnsInput by remember(state.settings.dnsServer) { mutableStateOf(state.settings.dnsServer) }
    var mtuInput by remember(state.settings.mtu) { mutableStateOf(state.settings.mtu.toString()) }
    var domainsInput by remember(state.settings.customDirectDomains) { mutableStateOf(state.settings.customDirectDomains) }

    val dnsAddress = remember(dnsInput) { DnsServerAddress.normalize(input = dnsInput) }
    val mtuError = mtuInput.toIntOrNull()?.let { it !in MTU_RANGE } ?: true

    LazyColumn(modifier = modifier, contentPadding = contentPadding) {
        if (!isLandscapeMode) {
            stickyHeader {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(top = 8.dp, bottom = 6.dp, start = 24.dp, end = 24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_reconnect_warning),
                        style = VpnTheme.typography.caption,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp, top = if (isLandscapeMode) 12.dp else 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenLogs)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.settings_view_logs),
                        style = VpnTheme.typography.sectionTitle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        item {
            ItemsGroup(title = stringResource(R.string.settings_group_app)) {
                SettingSwitchItem(
                    title = stringResource(R.string.settings_auto_start_title),
                    subtitle = stringResource(R.string.settings_auto_start_subtitle),
                    checked = state.settings.autoStartVpn,
                    onCheckedChange = { enabled ->
                        onEvent(SettingsEvent.Toggle(
                            setting = VpnSwitch.AUTO_START,
                            enabled = enabled,
                        ))
                    },
                )
            }
        }

        item {
            ItemsGroup(title = stringResource(R.string.settings_group_performance)) {
                SettingSwitchItem(
                    title = stringResource(R.string.settings_fake_ip_title),
                    subtitle = stringResource(R.string.settings_fake_ip_subtitle),
                    checked = state.settings.enableFakeIp,
                    onCheckedChange = { enabled ->
                        onEvent(SettingsEvent.Toggle(
                            setting = VpnSwitch.FAKE_IP,
                            enabled = enabled,
                        ))
                    },
                )
                BaseHorizontalDivider()
                SettingSwitchItem(
                    title = stringResource(R.string.settings_mux_title),
                    subtitle = stringResource(R.string.settings_mux_subtitle),
                    checked = state.settings.enableMux,
                    onCheckedChange = { enabled ->
                        onEvent(SettingsEvent.Toggle(
                            setting = VpnSwitch.MUX,
                            enabled = enabled,
                        ))
                    },
                )
                BaseHorizontalDivider()
                SettingSwitchItem(
                    title = stringResource(R.string.settings_ipv6_title),
                    subtitle = stringResource(R.string.settings_ipv6_subtitle),
                    checked = state.settings.enableIPv6,
                    onCheckedChange = { enabled ->
                        onEvent(SettingsEvent.Toggle(
                            setting = VpnSwitch.IPV6,
                            enabled = enabled,
                        ))
                    },
                )
            }
        }

        item {
            ItemsGroup(title = stringResource(R.string.settings_group_routing)) {
                SettingSwitchItem(
                    title = stringResource(R.string.settings_strict_route_title),
                    subtitle = stringResource(R.string.settings_strict_route_subtitle),
                    checked = state.settings.strictRoute,
                    onCheckedChange = { enabled ->
                        onEvent(SettingsEvent.Toggle(
                            setting = VpnSwitch.STRICT_ROUTE,
                            enabled = enabled,
                        ))
                    },
                )
                BaseHorizontalDivider()
                SettingSwitchItem(
                    title = stringResource(R.string.settings_adblock_title),
                    subtitle = stringResource(R.string.settings_adblock_subtitle),
                    checked = state.settings.enableAdBlock,
                    onCheckedChange = { enabled ->
                        onEvent(SettingsEvent.Toggle(
                            setting = VpnSwitch.AD_BLOCK,
                            enabled = enabled,
                        ))
                    },
                )
                BaseHorizontalDivider()
                SettingSwitchItem(
                    title = stringResource(R.string.settings_bypass_lan_title),
                    subtitle = stringResource(R.string.settings_bypass_lan_subtitle),
                    checked = state.settings.bypassLan,
                    onCheckedChange = { enabled ->
                        onEvent(SettingsEvent.Toggle(
                            setting = VpnSwitch.BYPASS_LAN,
                            enabled = enabled,
                        ))
                    },
                )
                BaseHorizontalDivider()
                SettingSwitchItem(
                    title = stringResource(R.string.settings_allow_lan_title),
                    subtitle = stringResource(R.string.settings_allow_lan_subtitle),
                    checked = state.settings.enableLocalProxy,
                    onCheckedChange = { enabled ->
                        onEvent(SettingsEvent.Toggle(
                            setting = VpnSwitch.LOCAL_PROXY,
                            enabled = enabled,
                        ))
                    },
                )
                if (state.settings.enableLocalProxy) {
                    LanProxyCredentialsSection(
                        state = state.credentials,
                        onToggle = { onEvent(SettingsEvent.ToggleLanCredentials) },
                    )
                }
            }
        }

        item {
            AdvancedTuningGroup(
                domainsInput = domainsInput,
                onDomainsChange = {
                    domainsInput = it
                    onEvent(SettingsEvent.ChangeDomains(value = it))
                },
                dnsInput = dnsInput,
                dnsError = dnsAddress == null,
                onDnsChange = { dnsInput = it },
                onDnsCommit = remember(dnsAddress, state.settings.dnsServer, onEvent) {
                    dnsAddress?.takeUnless { it == state.settings.dnsServer }?.let { address ->
                        { onEvent(SettingsEvent.ChangeDns(value = address)) }
                    }
                },
                mtuInput = mtuInput,
                mtuError = mtuError,
                onMtuChange = {
                    mtuInput = it
                    it.toIntOrNull()
                        ?.takeIf { value -> value in MTU_RANGE }
                        ?.let { onEvent(SettingsEvent.ChangeMtu(value = it)) }
                },
                logLevel = state.settings.logLevel,
                onLogLevelChange = { onEvent(SettingsEvent.ChangeLogLevel(value = it)) },
            )
        }
    }
}

@Composable
private fun LanProxyCredentialsSection(
    state: LanCredentialsState,
    onToggle: () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        TextButton(
            enabled = state != LanCredentialsState.Loading,
            onClick = onToggle,
        ) {
            Text(text = stringResource(id = if (state is LanCredentialsState.Visible) {
                R.string.lan_proxy_hide_credentials
            } else {
                R.string.lan_proxy_show_credentials
            }))
        }
        if (state is LanCredentialsState.Visible) {
            SelectionContainer {
                Text(
                    text = stringResource(R.string.lan_proxy_credentials, state.username, state.password),
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }
        }
        if (state == LanCredentialsState.Failed) {
            Text(
                text = stringResource(id = R.string.lan_proxy_credentials_failed),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdvancedTuningGroup(
    domainsInput: String,
    onDomainsChange: (String) -> Unit,
    dnsInput: String,
    dnsError: Boolean,
    onDnsChange: (String) -> Unit,
    onDnsCommit: (() -> Unit)?,
    mtuInput: String,
    mtuError: Boolean,
    onMtuChange: (String) -> Unit,
    logLevel: String,
    onLogLevelChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val saveDns: () -> Unit = remember(onDnsCommit, focusManager) {
        {
            onDnsCommit?.let {
                it()
                focusManager.clearFocus()
            }
        }
    }

    ItemsGroup(title = stringResource(R.string.settings_group_advanced)) {
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = domainsInput,
            onValueChange = onDomainsChange,
            label = { Text(stringResource(R.string.settings_split_domains_label)) },
            supportingText = { Text(stringResource(R.string.settings_split_domains_hint)) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Next
            ),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = dnsInput,
            onValueChange = onDnsChange,
            label = { Text(stringResource(R.string.settings_custom_dns_label)) },
            isError = dnsError,
            trailingIcon = {
                IconButton(
                    enabled = onDnsCommit != null,
                    onClick = saveDns,
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(id = R.string.save),
                    )
                }
            },
            supportingText = {
                Text(
                    stringResource(
                        if (dnsError) R.string.settings_custom_dns_error
                        else R.string.settings_custom_dns_hint,
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { saveDns() }),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = mtuInput,
            onValueChange = onMtuChange,
            label = { Text(stringResource(R.string.settings_mtu_label)) },
            isError = mtuError,
            supportingText = {
                Text(
                    stringResource(
                        if (mtuError) R.string.settings_mtu_error
                        else R.string.settings_mtu_hint,
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = logLevel.uppercase(),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.settings_log_level_label)) },
                supportingText = { Text(stringResource(R.string.settings_log_level_hint)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                logLevels.forEach { level ->
                    DropdownMenuItem(
                        text = { Text(level.uppercase()) },
                        onClick = { onLogLevelChange(level); expanded = false })
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
