package dev.practicejournal.day

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.practicejournal.R
import dev.practicejournal.components.LotusIcon
import dev.practicejournal.components.LotusStyle
import dev.practicejournal.theme.AppTheme

private val RingSize = 132.dp
private val RingWidth = 10.dp

/**
 * The day's progress (spec §4.2): a gold ring with "met / total" that turns into the gold
 * lotus when every goal is met. The figure always goes with the ring, because light-mode gold is
 * below 3:1 and must never be the only sign of progress (spec §4.7).
 */
@Composable
fun ProgressRing(met: Int, total: Int, modifier: Modifier = Modifier) {
    Box(modifier.size(RingSize), contentAlignment = Alignment.Center) {
        when {
            total == 0 -> Text(
                stringResource(R.string.day_nothing_due),
                style = AppTheme.type.label,
                color = AppTheme.colors.textSecondary,
            )
            met == total -> LotusIcon(
                Modifier.fillMaxSize().padding(AppTheme.spacing.s),
                contentDescription = stringResource(R.string.day_complete),
                style = LotusStyle.GOLD,
            )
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
