package com.yasliks.easy_hiddify_vpn.ui.screens.apps.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yasliks.business.apps.AppRoutingMode
import com.yasliks.easy_hiddify_vpn.R

@Composable
internal fun AppRoutingModePicker(
    mode: AppRoutingMode,
    enabled: Boolean,
    onModeChange: (AppRoutingMode) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        OutlinedButton(
            onClick = { expanded = true },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(id = mode.label), modifier = Modifier.weight(1f))
            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
        ) {
            AppRoutingMode.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(id = option.label)) },
                    onClick = {
                        expanded = false
                        onModeChange(option)
                    },
                )
            }
        }
    }
}

@get:StringRes
private val AppRoutingMode.label: Int
    get() = when (this) {
        AppRoutingMode.ALL -> R.string.app_routing_all
        AppRoutingMode.ONLY_SELECTED -> R.string.app_routing_only_selected
        AppRoutingMode.BYPASS_SELECTED -> R.string.app_routing_bypass_selected
    }
