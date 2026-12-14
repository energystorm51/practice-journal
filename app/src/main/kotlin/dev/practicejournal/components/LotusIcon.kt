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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.practicejournal.theme.AppTheme

/**
 * The drawn lotus that marks a complete day, in place of the 🪷 emoji, which HyperOS draws
 * in its own style and doesn't follow dark mode (spec §4.7). Five identical rounded petals
 * fan out from the leaf, none taller than the rest; the back pair is the deepest pink and
 * the centre the lightest. Thin [AppTheme.colors.surface] outlines keep the petals apart.
 *
 * [LotusStyle.GOLD] is the day screen's reward: every petal shades from deep gold at the
 * leaf to light gold at the tip.
 */
@Composable
fun LotusIcon(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    style: LotusStyle = LotusStyle.PINK,
) {
    val colors = AppTheme.colors
    val gold = Brush.verticalGradient(
        listOf(colors.goldLotusBase, colors.goldLotusTip),
        startY = PetalBase.y,
        endY = PETAL_TIP_Y,
    )
    fun fill(pink: Color): Brush = if (style == LotusStyle.GOLD) gold else SolidColor(pink)
    // Back pair, middle pair, centre: drawn in that order, so each sits in front of the last.
    val layers = listOf(
        fill(colors.lotusPetal) to listOf(-BACK_ANGLE, BACK_ANGLE),
        fill(colors.lotusPetalMid) to listOf(-MIDDLE_ANGLE, MIDDLE_ANGLE),
        fill(colors.lotusPetalFront) to listOf(0f),
    )
    val outline = colors.surface
    val described = if (contentDescription == null) modifier else {
        modifier.semantics { this.contentDescription = contentDescription }
    }
    Canvas(described) {
        // Drawn in a 100 × 100 box, scaled to the icon's size.
        scale(size.width / BOX, size.height / BOX, pivot = Offset.Zero) {
            drawOval(colors.lotusLeaf, topLeft = Offset(2f, 68f), size = Size(96f, 22f))
            layers.forEach { (fill, angles) ->
                angles.forEach { angle ->
                    rotate(angle, pivot = PetalBase) {
                        drawPath(Petal, fill)
                        drawPath(Petal, outline, style = Stroke(width = 2.5f))
                    }
                }
            }
        }
    }
}

/** Pink in the calendar and the streak line; gold on the day screen (spec §4.7). */
enum class LotusStyle { PINK, GOLD }

private const val BOX = 100f
private const val PETAL_TIP_Y = 29f
private const val BACK_ANGLE = 64f
private const val MIDDLE_ANGLE = 32f

/** Every petal turns about the point where it meets the leaf. */
private val PetalBase = Offset(50f, 77f)

/** One upright petal with a rounded tip; the others are this one turned. */
private val Petal = Path().apply {
    moveTo(50f, 77f)
    cubicTo(39f, 67f, 37f, 47f, 43f, 34f)
    cubicTo(46f, 28f, 54f, 28f, 57f, 34f)
    cubicTo(63f, 47f, 61f, 67f, 50f, 77f)
    close()
}

@Preview
@Composable
private fun LotusIconPreview() {
    Row {
        listOf(false, true).forEach { dark ->
            AppTheme(darkTheme = dark) {
                Row(Modifier.background(AppTheme.colors.surface).padding(AppTheme.spacing.s)) {
                    LotusIcon(Modifier.size(64.dp))
                    LotusIcon(Modifier.padding(start = AppTheme.spacing.s).size(20.dp))
                    LotusIcon(Modifier.padding(start = AppTheme.spacing.s).size(64.dp), style = LotusStyle.GOLD)
                }
            }
        }
    }
}
