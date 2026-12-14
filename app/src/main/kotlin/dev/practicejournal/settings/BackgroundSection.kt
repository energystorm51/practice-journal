package dev.practicejournal.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.practicejournal.R
import dev.practicejournal.notify.SystemPage
import dev.practicejournal.theme.AppTheme

/** 让提醒准时到达: shortcuts to the pages that stop HyperOS silencing reminders. */
@Composable
internal fun BackgroundSection(onOpenPage: (SystemPage) -> Unit) {
    SettingsSection(R.string.settings_background) {
        PageRow(R.string.settings_notifications) { onOpenPage(SystemPage.NOTIFICATIONS) }
        HorizontalDivider(color = AppTheme.colors.border)
        PageRow(R.string.settings_autostart) { onOpenPage(SystemPage.AUTOSTART) }
        HorizontalDivider(color = AppTheme.colors.border)
        PageRow(R.string.settings_battery) { onOpenPage(SystemPage.BATTERY) }
    }
}

@Composable
private fun PageRow(label: Int, onClick: () -> Unit) {
    SettingsRow(label = stringResource(label), onClick = onClick) {
        Icon(
            painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = AppTheme.colors.textSecondary,
        )
    }
}

/** Shown at the top of 设置 while 每日提醒 is on but Android is blocking the app's notifications. */
@Composable
internal fun NotificationsBanner(onFix: () -> Unit) {
    val spacing = AppTheme.spacing
    Surface(shape = AppTheme.shapes.card, color = AppTheme.colors.warningContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(start = spacing.l, end = spacing.s, top = spacing.xs, bottom = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            Text(
                stringResource(R.string.settings_banner),
                style = AppTheme.type.body,
                color = AppTheme.colors.warning,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onFix, colors = ButtonDefaults.textButtonColors(contentColor = AppTheme.colors.warning)) {
                Text(stringResource(R.string.settings_banner_fix))
            }
        }
    }
}
