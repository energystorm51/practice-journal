package dev.practicejournal.day

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.practicejournal.R
import dev.practicejournal.theme.AppTheme
import dev.practicejournal.theme.textButtonColors

internal const val UNSAVED_BANNER_TAG = "unsaved_banner"

/**
 * 有未保存的修改: a quick edit's question after a tap off its box (spec §3.2). A light card
 * at the bottom of the screen naming the change, with 放弃 (put the old count back) and 保存.
 */
@Composable
fun UnsavedBanner(
    name: String,
    saved: Int,
    typed: Int,
    unit: String,
    onDiscard: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = AppTheme.shapes.card,
        color = AppTheme.colors.surface,
        border = BorderStroke(DividerDefaults.Thickness, AppTheme.colors.border),
        shadowElevation = BannerElevation,
        modifier = modifier
            .fillMaxWidth()
            .testTag(UNSAVED_BANNER_TAG)
            // Read out as it appears, since it stops the tap that raised it.
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(Modifier.padding(start = AppTheme.spacing.l, top = AppTheme.spacing.m, end = AppTheme.spacing.s)) {
            Text(stringResource(R.string.day_unsaved_title), style = AppTheme.type.body, color = AppTheme.colors.textPrimary)
            Text(
                stringResource(R.string.day_unsaved_change, name, saved, typed, unit),
                style = AppTheme.type.label,
                color = AppTheme.colors.textSecondary,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    onClick = onDiscard,
                    colors = ButtonDefaults.textButtonColors(contentColor = AppTheme.colors.textSecondary),
                ) { Text(stringResource(R.string.day_discard_confirm)) }
                TextButton(onClick = onSave, colors = textButtonColors()) { Text(stringResource(R.string.common_save)) }
            }
        }
    }
}

private val BannerElevation = 6.dp
