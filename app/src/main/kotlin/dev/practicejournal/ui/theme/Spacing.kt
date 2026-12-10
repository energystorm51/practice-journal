package dev.practicejournal.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Spacing tokens (spec §4.7): a 4 dp grid. */
@Immutable
data class AppSpacing(
    val xs: Dp = 4.dp,
    val s: Dp = 8.dp,
    val m: Dp = 12.dp,
    val l: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    /** Side padding on every screen. */
    val screenEdge: Dp = 16.dp,
    /** The smallest size of anything that can be tapped. */
    val minTouchTarget: Dp = 48.dp,
)

internal val LocalAppSpacing = staticCompositionLocalOf { AppSpacing() }
