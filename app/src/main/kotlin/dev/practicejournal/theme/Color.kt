package dev.practicejournal.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Role tokens (spec §4.7, layer 2). Each colour is named by its job, not its hue,
 * so the same name stays true in dark mode. The light and dark values live in
 * Palette.kt, the only file that sees the primitives.
 */
@Immutable
data class AppColors(
    val background: Color,
    val surface: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentText: Color,
    val accentContainer: Color,
    val lotusPetal: Color,
    val lotusPetalMid: Color,
    val lotusPetalFront: Color,
    val goldLotusBase: Color,
    val goldLotusTip: Color,
    val lotusLeaf: Color,
    val statusRecorded: Color,
    val statusMissing: Color,
    val specialDate: Color,
    val specialDateContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val isDark: Boolean,
)

internal val LocalAppColors = staticCompositionLocalOf { LightAppColors }

/**
 * The Material 3 mapping from spec §4.7, so built-in buttons, checkboxes, the tab
 * bar and sheets follow the theme without extra styling.
 */
internal fun AppColors.toColorScheme(): ColorScheme {
    val scheme = if (isDark) darkColorScheme() else lightColorScheme()
    return scheme.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentContainer,
        onPrimaryContainer = textPrimary,
        inversePrimary = accent,
        // Material draws some text in secondary and tertiary, such as the selected tab's
        // label, so they take accentText: gold is never used for text (spec §4.7).
        // The tab bar's selected pill reads secondaryContainer.
        secondary = accentText,
        onSecondary = surface,
        secondaryContainer = accentContainer,
        onSecondaryContainer = textPrimary,
        tertiary = accentText,
        onTertiary = surface,
        tertiaryContainer = accentContainer,
        onTertiaryContainer = textPrimary,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surface,
        onSurfaceVariant = textSecondary,
        // Cards, sheets and the tab bar all use `surface` (spec §4.7), and Material
        // would otherwise tint raised surfaces gold.
        surfaceTint = surface,
        surfaceBright = surface,
        surfaceDim = surface,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surface,
        inverseSurface = textPrimary,
        inverseOnSurface = background,
        outline = border,
        outlineVariant = border,
        error = specialDate,
        onError = surface,
        errorContainer = specialDateContainer,
        onErrorContainer = specialDate,
    )
}
