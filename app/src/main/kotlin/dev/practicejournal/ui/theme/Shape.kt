package dev.practicejournal.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Shape tokens (spec §4.7). */
@Immutable
data class AppShapes(
    /** Cards and sheets. */
    val card: Shape,
    /** Calendar cells and the number box. */
    val cell: Shape,
    /** Chips and buttons. */
    val pill: Shape,
)

private val CardCorners = RoundedCornerShape(14.dp)
private val CellCorners = RoundedCornerShape(10.dp)

internal val DefaultAppShapes = AppShapes(
    card = CardCorners,
    cell = CellCorners,
    pill = CircleShape,
)

internal val LocalAppShapes = staticCompositionLocalOf { DefaultAppShapes }

/** Material's shape slots: small fields use `cell`, cards and sheets use `card`. */
internal fun AppShapes.toMaterialShapes(): Shapes = Shapes(
    extraSmall = CellCorners,
    small = CellCorners,
    medium = CardCorners,
    large = CardCorners,
    extraLarge = CardCorners,
)
