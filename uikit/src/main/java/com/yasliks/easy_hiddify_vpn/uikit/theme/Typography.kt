package com.yasliks.easy_hiddify_vpn.uikit.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

object VpnTypography {
    private val regular = TextStyle(fontFamily = FontFamily.Default)
    private val heading = regular.copy(fontWeight = FontWeight.SemiBold)

    private val headlineLarge = heading.copy(
        fontSize = 32.sp,
        lineHeight = 40.sp,
    )
    private val headlineMedium = heading.copy(
        fontSize = 28.sp,
        lineHeight = 36.sp,
    )
    private val headlineSmall = heading.copy(
        fontSize = 24.sp,
        lineHeight = 32.sp,
    )

    val screenTitle = heading.copy(
        fontSize = 22.sp,
        lineHeight = 28.sp,
    )
    val sectionTitle = heading.copy(
        fontSize = 16.sp,
        lineHeight = 24.sp,
    )
    val itemTitle = heading.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
    val body = regular.copy(
        fontSize = 16.sp,
        lineHeight = 24.sp,
    )
    val bodyCompact = regular.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
    val caption = regular.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.02.em,
    )
    val captionCompact = caption.copy(fontSize = 11.sp)
    val statusLabel = caption.copy(
        fontSize = 10.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
    )
    val terminal = statusLabel.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
    )

    internal val material = Typography(
        displayLarge = headlineLarge,
        displayMedium = headlineMedium,
        displaySmall = headlineSmall,
        headlineLarge = headlineLarge,
        headlineMedium = headlineMedium,
        headlineSmall = headlineSmall,
        titleLarge = screenTitle,
        titleMedium = sectionTitle,
        titleSmall = itemTitle,
        bodyLarge = body,
        bodyMedium = bodyCompact,
        bodySmall = caption,
        labelLarge = itemTitle,
        labelMedium = caption,
        labelSmall = captionCompact,
    )
}
