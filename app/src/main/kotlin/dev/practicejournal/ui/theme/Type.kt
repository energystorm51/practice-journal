package dev.practicejournal.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Type tokens (spec §4.7). No fonts are bundled: headings use the system serif
 * (Noto Serif CJK on Android) and everything else the system sans.
 */
@Immutable
data class AppTypography(
    val displayMonth: TextStyle,
    val titleDate: TextStyle,
    val body: TextStyle,
    val label: TextStyle,
    val lunar: TextStyle,
)

internal val DefaultAppTypography = AppTypography(
    displayMonth = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    titleDate = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 28.sp,
    ),
    body = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    label = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    lunar = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    ),
)

internal val LocalAppTypography = staticCompositionLocalOf { DefaultAppTypography }

/** Material's text slots, so built-in components use the same type as the screens. */
internal fun AppTypography.toMaterialTypography(): Typography = Typography().copy(
    headlineSmall = displayMonth,
    titleLarge = titleDate,
    bodyLarge = body,
    bodyMedium = body,
    labelLarge = label,
    labelMedium = label,
    labelSmall = lunar,
)
