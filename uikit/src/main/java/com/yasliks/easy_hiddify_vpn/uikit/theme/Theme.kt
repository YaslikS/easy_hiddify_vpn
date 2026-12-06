package com.yasliks.easy_hiddify_vpn.uikit.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalVpnColors = staticCompositionLocalOf { LightVpnColors }

object VpnTheme {
    val colors: VpnColors
        @Composable @ReadOnlyComposable
        get() = LocalVpnColors.current

    val typography: VpnTypography = VpnTypography
}

@Composable
fun EasyHiddifyVpnTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isConnected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkVpnColors else LightVpnColors
    val scheme = remember(colors, isConnected) {
        if (isConnected) colors.connectedScheme() else colors.material
    }
    val selection = remember(scheme.primary, darkTheme) {
        TextSelectionColors(
            handleColor = scheme.primary,
            backgroundColor = scheme.primary.copy(alpha = if (darkTheme) 0.28f else 0.22f),
        )
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = VpnTypography.material,
    ) {
        CompositionLocalProvider(
            LocalVpnColors provides colors,
            LocalTextSelectionColors provides selection,
            content = content,
        )
    }
}
