package dev.practicejournal.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * The 暖金 · 金莲 theme (spec §4.7). Wrap every screen in it. Dark mode follows the
 * configuration, which 外观 in 设置 can pin to light or dark (see applyThemeChoice).
 */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkAppColors else LightAppColors
    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalAppTypography provides DefaultAppTypography,
        LocalAppShapes provides DefaultAppShapes,
        LocalAppSpacing provides AppSpacing(),
    ) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(),
            typography = DefaultAppTypography.toMaterialTypography(),
            shapes = DefaultAppShapes.toMaterialShapes(),
            content = content,
        )
    }
}

/** How screens read the tokens: `AppTheme.colors.lotusPetal`, `AppTheme.type.body`. */
object AppTheme {
    val colors: AppColors
        @Composable @ReadOnlyComposable get() = LocalAppColors.current

    val type: AppTypography
        @Composable @ReadOnlyComposable get() = LocalAppTypography.current

    val shapes: AppShapes
        @Composable @ReadOnlyComposable get() = LocalAppShapes.current

    val spacing: AppSpacing
        @Composable @ReadOnlyComposable get() = LocalAppSpacing.current
}
