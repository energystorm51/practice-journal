package dev.practicejournal.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.practicejournal.theme.AppTheme

/**
 * The drawn lotus that marks a complete day, in place of the 🪷 emoji, which HyperOS draws
 * in its own style and doesn't follow dark mode. Petals and leaf use the theme's lotus
 * tokens; thin [AppTheme.colors.surface] outlines keep the petals apart.
 */
@Composable
fun LotusIcon(modifier: Modifier = Modifier, contentDescription: String? = null) {
    val petal = AppTheme.colors.lotusPetal
    val leaf = AppTheme.colors.lotusLeaf
    val outline = AppTheme.colors.surface
    val described = if (contentDescription == null) modifier else {
        modifier.semantics { this.contentDescription = contentDescription }
    }
    Canvas(described) {
        // Drawn in a 100 × 100 box, scaled to the icon's size.
        scale(size.width / BOX, size.height / BOX, pivot = Offset.Zero) {
            drawOval(leaf, topLeft = Offset(2f, 68f), size = Size(96f, 22f))
            OuterPetals.forEach { drawPetal(it, petal, outline) }
            InnerPetals.forEach { drawPetal(it, petal, outline) }
        }
    }
}

private const val BOX = 100f

private fun DrawScope.drawPetal(path: Path, fill: Color, outline: Color) {
    drawPath(path, fill)
    drawPath(path, outline, style = Stroke(width = 2.5f))
}

private fun petal(build: Path.() -> Unit) = Path().apply { build(); close() }

private val OuterPetals = listOf(
    petal { moveTo(50f, 76f); cubicTo(30f, 68f, 8f, 54f, 4f, 32f); cubicTo(24f, 32f, 44f, 50f, 50f, 76f) },
    petal { moveTo(50f, 76f); cubicTo(70f, 68f, 92f, 54f, 96f, 32f); cubicTo(76f, 32f, 56f, 50f, 50f, 76f) },
)

private val InnerPetals = listOf(
    petal { moveTo(50f, 77f); cubicTo(34f, 64f, 26f, 42f, 31f, 18f); cubicTo(44f, 30f, 52f, 52f, 50f, 77f) },
    petal { moveTo(50f, 77f); cubicTo(66f, 64f, 74f, 42f, 69f, 18f); cubicTo(56f, 30f, 48f, 52f, 50f, 77f) },
    petal { moveTo(50f, 78f); cubicTo(40f, 60f, 40f, 32f, 50f, 8f); cubicTo(60f, 32f, 60f, 60f, 50f, 78f) },
)

@Preview
@Composable
private fun LotusIconPreview() {
    Row {
        listOf(false, true).forEach { dark ->
            AppTheme(darkTheme = dark) {
                Row(Modifier.background(AppTheme.colors.surface).padding(AppTheme.spacing.s)) {
                    LotusIcon(Modifier.size(64.dp))
                    LotusIcon(Modifier.padding(start = AppTheme.spacing.s).size(20.dp))
                }
            }
        }
    }
}
