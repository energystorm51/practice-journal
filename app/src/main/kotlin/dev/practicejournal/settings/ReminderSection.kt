package dev.practicejournal.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.practicejournal.R
import dev.practicejournal.core.settings.model.SettingsLimits
import dev.practicejournal.theme.AppTheme
import dev.practicejournal.theme.textButtonColors
import java.time.LocalTime

internal const val REMINDERS_SWITCH_TAG = "reminders_switch"

/** 提醒: the switch, the first time and the interval, with the day's times underneath. */
@Composable
internal fun ReminderSection(state: SettingsUiState, actions: SettingsActions) {
    SettingsSection(R.string.settings_reminders) {
        SettingsRow(
            label = stringResource(R.string.settings_reminders_on),
            onClick = { actions.onRemindersOn(!state.remindersOn) },
        ) {
            Switch(
                checked = state.remindersOn,
                onCheckedChange = actions.onRemindersOn,
                modifier = Modifier.testTag(REMINDERS_SWITCH_TAG),
            )
        }
        HorizontalDivider(color = AppTheme.colors.border)
        SettingsRow(
            label = stringResource(R.string.settings_first_reminder),
            enabled = state.remindersOn,
            onClick = actions.onPickTime,
        ) {
            Text(timeText(state.firstReminder), style = AppTheme.type.body, color = valueColor(state.remindersOn))
        }
        HorizontalDivider(color = AppTheme.colors.border)
        SettingsRow(
            label = stringResource(R.string.settings_interval),
            detail = if (state.remindersOn) {
                stringResource(
                    R.string.settings_todays_times,
                    state.todaysTimes.map { timeText(it) }.joinToString(stringResource(R.string.settings_times_separator)),
                )
            } else {
                null
            },
            enabled = state.remindersOn,
        ) {
            IntervalStepper(state.intervalHours, state.remindersOn, actions)
        }
    }
    if (state.pickingTime) {
        TimeDialog(state.firstReminder, actions.onTimePicked, actions.onTimeDismiss)
    }
}

@Composable
private fun IntervalStepper(hours: Int, enabled: Boolean, actions: SettingsActions) {
    val down = stringResource(R.string.settings_interval_down)
    val up = stringResource(R.string.settings_interval_up)
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = actions.onIntervalDown,
            enabled = enabled && hours > SettingsLimits.MIN_INTERVAL_HOURS,
            modifier = Modifier.semantics { contentDescription = down },
        ) { Text(stringResource(R.string.settings_minus), style = AppTheme.type.titleDate) }
        Text(
            pluralStringResource(R.plurals.settings_interval_hours, hours, hours),
            style = AppTheme.type.body,
            color = valueColor(enabled),
        )
        IconButton(
            onClick = actions.onIntervalUp,
            enabled = enabled && hours < SettingsLimits.MAX_INTERVAL_HOURS,
            modifier = Modifier.semantics { contentDescription = up },
        ) { Text(stringResource(R.string.settings_plus), style = AppTheme.type.titleDate) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(initial: LocalTime, onPicked: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val picker = rememberTimePickerState(initial.hour, initial.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_first_reminder)) },
        text = { TimePicker(picker) },
        confirmButton = {
            TextButton(onClick = { onPicked(LocalTime.of(picker.hour, picker.minute)) }, colors = textButtonColors()) {
                Text(stringResource(R.string.common_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = textButtonColors()) { Text(stringResource(R.string.common_cancel)) }
        },
    )
}

/** One line of a settings card: a label (and an optional detail line) with its control on the right. */
@Composable
internal fun SettingsRow(
    label: String,
    detail: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    control: @Composable () -> Unit,
) {
    val spacing = AppTheme.spacing
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = spacing.minTouchTarget)
            .then(if (onClick != null) Modifier.clickable(enabled = enabled, onClick = onClick) else Modifier)
            .padding(horizontal = spacing.l, vertical = spacing.s),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.m),
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = AppTheme.type.body, color = valueColor(enabled, AppTheme.colors.textPrimary))
            if (detail != null) {
                Text(detail, style = AppTheme.type.label, color = AppTheme.colors.textSecondary)
            }
        }
        control()
    }
}

@Composable
private fun valueColor(enabled: Boolean, color: Color = AppTheme.colors.accentText) =
    if (enabled) color else AppTheme.colors.textSecondary

/** 08:00, from the format in strings_settings.xml. */
@Composable
internal fun timeText(time: LocalTime): String = stringResource(R.string.settings_time, time.hour, time.minute)
