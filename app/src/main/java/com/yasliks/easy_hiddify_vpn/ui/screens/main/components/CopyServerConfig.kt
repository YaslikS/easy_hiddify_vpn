package com.yasliks.easy_hiddify_vpn.ui.screens.main.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipDescription
import android.os.Build
import android.os.PersistableBundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import com.yasliks.business.servers.SavedServer
import com.yasliks.easy_hiddify_vpn.R
import com.yasliks.easy_hiddify_vpn.ui.screens.main.ServerViewModel
import com.yasliks.easy_hiddify_vpn.utils.ServerConfigLimits
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun rememberCopyServerConfig(viewModel: ServerViewModel): (SavedServer) -> Unit {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var exportServerId by rememberSaveable { mutableStateOf<Int?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        val id = exportServerId
        exportServerId = null
        if (id != null && uri != null) {
            scope.launch {
                val saved = try {
                    val config = checkNotNull(viewModel.getServer(id = id)).config
                    withContext(context = Dispatchers.IO) {
                        checkNotNull(context.contentResolver.openOutputStream(uri)).use { output ->
                            output.writer(Charsets.UTF_8).use { writer -> writer.write(config) }
                        }
                    }
                    true
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    false
                }
                Toast.makeText(
                    context,
                    if (saved) R.string.config_exported else R.string.config_export_failed,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }
    return remember(clipboard, context, exportLauncher, scope) {
        { server ->
            scope.launch {
                val copied = if (ServerConfigLimits.fitsClipboard(config = server.config)) {
                    try {
                        val clip = ClipData.newPlainText(null, server.config)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            clip.description.extras = PersistableBundle().apply {
                                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                            }
                        }
                        clipboard.setClipEntry(clipEntry = ClipEntry(clip))
                        true
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: RuntimeException) {
                        false
                    }
                } else {
                    false
                }
                if (copied) {
                    Toast.makeText(context, R.string.config_copied, Toast.LENGTH_SHORT).show()
                } else if (exportServerId == null) {
                    exportServerId = server.id
                    Toast.makeText(context, R.string.config_export_instead, Toast.LENGTH_SHORT).show()
                    try {
                        exportLauncher.launch(input = "vpn-config.txt")
                    } catch (_: ActivityNotFoundException) {
                        exportServerId = null
                        Toast.makeText(context, R.string.config_export_failed, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
