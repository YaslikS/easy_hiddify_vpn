package com.yasliks.easy_hiddify_vpn.uikit.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
class VpnColors internal constructor(
    internal val material: ColorScheme,
    val isDark: Boolean,
    val success: Color,
    val warning: Color,
    val slow: Color,
    val upload: Color,
) {
    val connectedSurface = Color(0xFF226D43)
    val onConnectedSurface = Color(0xFFFFFFFF)
    val connectedOverlay = Color(0x33000000)
    val connectedSuccess = Color(0xFFD4F7DD)
    val connectedWarning = Color(0xFFFFE6A7)
    val connectedSlow = Color(0xFFFFD8D6)
    val terminalSurface = Color(0xFF151D27)
    val terminalText = Color(0xFFE0E7EF)
    val terminalWarning = Color(0xFFFFCE6A)
    val terminalError = Color(0xFFFF9B98)
}

private val LightScheme = lightColorScheme(
    primary = Color(0xFF245A8C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4E7FB),
    onPrimaryContainer = Color(0xFF12385C),
    inversePrimary = Color(0xFFA9CFFF),
    secondary = Color(0xFF4A6073),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E7F4),
    onSecondaryContainer = Color(0xFF263D50),
    tertiary = Color(0xFF386660),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBFECE4),
    onTertiaryContainer = Color(0xFF16443E),
    background = Color(0xFFF4F7FB),
    onBackground = Color(0xFF172331),
    surface = Color(0xFFF8FAFD),
    onSurface = Color(0xFF172331),
    surfaceVariant = Color(0xFFE0E8F0),
    onSurfaceVariant = Color(0xFF455667),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F4F9),
    surfaceContainer = Color(0xFFEAF0F6),
    surfaceContainerHigh = Color(0xFFE4ECF4),
    surfaceContainerHighest = Color(0xFFDEE7F0),
    surfaceDim = Color(0xFFD8E1EA),
    surfaceBright = Color(0xFFF8FAFD),
    outline = Color(0xFF687B8D),
    outlineVariant = Color(0xFFBAC8D5),
    inverseSurface = Color(0xFF293949),
    inverseOnSurface = Color(0xFFEDF4FA),
    error = Color(0xFFAA2935),
    onError = Color.White,
    errorContainer = Color(0xFFFFDADD),
    onErrorContainer = Color(0xFF711722),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFA9CFFF),
    onPrimary = Color(0xFF083457),
    primaryContainer = Color(0xFF19456C),
    onPrimaryContainer = Color(0xFFD4E7FB),
    inversePrimary = Color(0xFF245A8C),
    secondary = Color(0xFFB5C9DA),
    onSecondary = Color(0xFF203646),
    secondaryContainer = Color(0xFF304658),
    onSecondaryContainer = Color(0xFFD9E7F4),
    tertiary = Color(0xFF9CD2C8),
    onTertiary = Color(0xFF0D3934),
    tertiaryContainer = Color(0xFF22504A),
    onTertiaryContainer = Color(0xFFBFECE4),
    background = Color(0xFF0C1218),
    onBackground = Color(0xFFE2E9F1),
    surface = Color(0xFF111A23),
    onSurface = Color(0xFFE2E9F1),
    surfaceVariant = Color(0xFF263545),
    onSurfaceVariant = Color(0xFFBECAD7),
    surfaceContainerLowest = Color(0xFF080D12),
    surfaceContainerLow = Color(0xFF141E28),
    surfaceContainer = Color(0xFF1A2530),
    surfaceContainerHigh = Color(0xFF202D3A),
    surfaceContainerHighest = Color(0xFF293847),
    surfaceDim = Color(0xFF111A23),
    surfaceBright = Color(0xFF344453),
    outline = Color(0xFF8A9CAD),
    outlineVariant = Color(0xFF425363),
    inverseSurface = Color(0xFFE2E9F1),
    inverseOnSurface = Color(0xFF263747),
    error = Color(0xFFFFB3B7),
    onError = Color(0xFF640E1A),
    errorContainer = Color(0xFF841E2B),
    onErrorContainer = Color(0xFFFFDADD),
)

internal val LightVpnColors = VpnColors(
    material = LightScheme,
    isDark = false,
    success = Color(0xFF226D43),
    warning = Color(0xFF8B5000),
    slow = LightScheme.error,
    upload = LightScheme.primary,
)

internal val DarkVpnColors = VpnColors(
    material = DarkScheme,
    isDark = true,
    success = Color(0xFF8BD7A6),
    warning = Color(0xFFFFCC7A),
    slow = DarkScheme.error,
    upload = DarkScheme.primary,
)

internal fun VpnColors.connectedScheme(): ColorScheme = if (isDark) {
    material.copy(
        primary = success,
        onPrimary = Color(0xFF07371D),
        primaryContainer = Color(0xFF155331),
        onPrimaryContainer = Color(0xFFC1F0CF),
        inversePrimary = LightVpnColors.success,
        secondaryContainer = Color(0xFF244637),
        onSecondaryContainer = Color(0xFFCCE9D6),
        surfaceTint = success,
    )
} else {
    material.copy(
        primary = success,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCDECD8),
        onPrimaryContainer = Color(0xFF143D28),
        inversePrimary = DarkVpnColors.success,
        secondaryContainer = Color(0xFFDDEDE1),
        onSecondaryContainer = Color(0xFF234632),
        surfaceTint = success,
    )
}
