package dev.practicejournal.day

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.practicejournal.R
import dev.practicejournal.components.LotusIcon
import dev.practicejournal.components.LotusStyle
import dev.practicejournal.theme.AppTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val RingSize = 132.dp
private val RingWidth = 10.dp

internal const val SPARKLE_TAG = "ring_sparkle"

/**
 * The day's progress (spec §4.2): a gold ring with "met / total" that turns into the gold
 * lotus when every goal is met. The figure always goes with the ring, because light-mode gold is
 * below 3:1 and must never be the only sign of progress (spec §4.7).
 *
 * Each new [celebration] number plays the gold sparkle once: the full ring flashes, sparks burst
 * out from it, and the lotus fades in where it was.
 */
@Composable
fun ProgressRing(met: Int, total: Int, modifier: Modifier = Modifier, celebration: Int = 0) {
    Box(modifier.size(RingSize), contentAlignment = Alignment.Center) {
        when {
            total == 0 -> Text(
                stringResource(R.string.day_nothing_due),
                style = AppTheme.type.label,
                color = AppTheme.colors.textSecondary,
            )
            met == total -> CompleteRing(celebration)
            else -> {
                val track = AppTheme.colors.accentContainer
                val progress = AppTheme.colors.accent
                Canvas(Modifier.fillMaxSize().padding(RingWidth / 2)) {
                    val stroke = Stroke(width = RingWidth.toPx(), cap = StrokeCap.Round)
                    drawArc(track, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = stroke)
                    drawArc(progress, startAngle = -90f, sweepAngle = 360f * met / total, useCenter = false, style = stroke)
                }
                Text(
                    stringResource(R.string.day_ring_progress, met, total),
                    style = AppTheme.type.titleDate,
                    color = AppTheme.colors.textPrimary,
                )
            }
        }
    }
}

/**
 * The lotus, with the sparkle while one is playing. Time runs from 0 to 1 over [SPARKLE_MS];
 * when Android's "remove animations" setting is on, Compose jumps straight to 1: just the lotus.
 */
@Composable
private fun CompleteRing(celebration: Int) {
    val time = remember { Animatable(if (celebration > 0) 0f else 1f) }
    LaunchedEffect(celebration) {
        if (celebration > 0) {
            time.snapTo(0f)
            time.animateTo(1f, tween(SPARKLE_MS, easing = LinearEasing))
        }
    }
    val t = time.value
    if (t < 1f) {
        val ring = AppTheme.colors.accent
        val sparks = listOf(AppTheme.colors.accent, AppTheme.colors.goldLotusTip)
        // Sparks fly past the ring's edge, so this draws beyond its own bounds on purpose.
        Canvas(Modifier.fillMaxSize().padding(RingWidth / 2).testTag(SPARKLE_TAG)) {
            val radius = size.minDimension / 2
            // The full ring flashes, then grows a little as it fades.
            val fade = phase(t, 0.28f, 0.6f)
            if (fade < 1f) {
                scale(1f + 0.12f * fade) {
                    val glow = 1f - phase(t, 0f, 0.33f)
                    if (glow > 0f) {
                        drawCircle(sparks[1], radius, alpha = 0.5f * glow, style = Stroke(RingWidth.toPx() * 2.2f))
                    }
                    drawCircle(ring, radius, alpha = 1f - fade, style = Stroke(RingWidth.toPx()))
                }
            }
            // Eighteen sparks burst outward from the ring and shrink away.
            val burst = phase(t, 0f, 0.72f)
            if (burst < 1f) {
                val out = 1f - (1f - burst) * (1f - burst)
                repeat(SPARKS) { i ->
                    val angle = 2 * PI * i / SPARKS
                    val distance = radius + out * 44.dp.toPx()
                    val dot = (if (i % 3 == 0) 4.5f else 3f).dp.toPx() * (1f - 0.8f * out)
                    drawCircle(
                        sparks[i % 2],
                        dot,
                        center = center + Offset((cos(angle) * distance).toFloat(), (sin(angle) * distance).toFloat()),
                        alpha = 1f - out,
                    )
                }
            }
        }
    }
    val bloom = phase(t, 0.42f, 0.85f)
    LotusIcon(
        Modifier
            .fillMaxSize()
            .padding(AppTheme.spacing.s)
            .graphicsLayer {
                alpha = bloom
                scaleX = 0.9f + 0.1f * bloom
                scaleY = 0.9f + 0.1f * bloom
            },
        contentDescription = stringResource(R.string.day_complete),
        style = LotusStyle.GOLD,
    )
}

/** How far [t] is through the part of the sparkle from [start] to [end], from 0 to 1. */
private fun phase(t: Float, start: Float, end: Float): Float = ((t - start) / (end - start)).coerceIn(0f, 1f)

private const val SPARKLE_MS = 900
private const val SPARKS = 18
