package dev.practicejournal.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.practicejournal.R
import dev.practicejournal.core.settings.model.ThemeChoice
import dev.practicejournal.notify.SystemPage
import dev.practicejournal.notify.openSystemPage
import dev.practicejournal.notify.remindersAllowed
import dev.practicejournal.theme.AppTheme
import dev.practicejournal.theme.segmentedButtonColors
import java.time.LocalTime

/** What 设置 can ask for. Defaults do nothing, so a test passes only the ones it checks. */
data class SettingsActions(
    val onTheme: (ThemeChoice) -> Unit = {},
    val onRemindersOn: (Boolean) -> Unit = {},
    val onPickTime: () -> Unit = {},
    val onTimePicked: (LocalTime) -> Unit = {},
    val onTimeDismiss: () -> Unit = {},
    val onIntervalDown: () -> Unit = {},
    val onIntervalUp: () -> Unit = {},
    val onOpenPage: (SystemPage) -> Unit = {},
)

/** 设置 (spec §4.5). */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onNotificationsChecked(remindersAllowed(context)) }
    // Opening a system page needs the screen's context, so it doesn't go through the ViewModel.
    val actions = remember(viewModel) { viewModel.actions.copy(onOpenPage = { openSystemPage(context, it) }) }
    SettingsContent(state, actions, modifier)
}

@Composable
internal fun SettingsContent(state: SettingsUiState, actions: SettingsActions, modifier: Modifier = Modifier) {
    val spacing = AppTheme.spacing
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenEdge)
            .padding(bottom = spacing.xl),
        verticalArrangement = Arrangement.spacedBy(spacing.l),
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = AppTheme.type.displayMonth,
            color = AppTheme.colors.textPrimary,
            modifier = Modifier.padding(top = spacing.l),
        )
        if (state.loading) return@Column
        if (state.notificationsBlocked) NotificationsBanner { actions.onOpenPage(SystemPage.NOTIFICATIONS) }
        ReminderSection(state, actions)
        SettingsSection(R.string.settings_appearance) {
            ThemeChoices(state.theme, actions.onTheme, Modifier.padding(spacing.m))
        }
        BackgroundSection(actions.onOpenPage)
    }
}

/** A labelled card, like the type groups in 功课. */
@Composable
internal fun SettingsSection(@StringRes label: Int, content: @Composable () -> Unit) {
    Column {
        Text(
            stringResource(label),
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
            modifier = Modifier.padding(bottom = AppTheme.spacing.s),
        )
        Surface(
            shape = AppTheme.shapes.card,
            color = AppTheme.colors.surface,
            border = BorderStroke(DividerDefaults.Thickness, AppTheme.colors.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column { content() }
        }
    }
}

private val ThemeChoice.labelRes: Int
    get() = when (this) {
        ThemeChoice.SYSTEM -> R.string.settings_theme_system
        ThemeChoice.LIGHT -> R.string.settings_theme_light
        ThemeChoice.DARK -> R.string.settings_theme_dark
    }

@Composable
private fun ThemeChoices(selected: ThemeChoice, onTheme: (ThemeChoice) -> Unit, modifier: Modifier = Modifier) {
    val choices = ThemeChoice.entries
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        choices.forEachIndexed { i, choice ->
            SegmentedButton(
                selected = choice == selected,
                onClick = { onTheme(choice) },
                shape = SegmentedButtonDefaults.itemShape(i, choices.size),
                colors = segmentedButtonColors(),
                icon = {},
            ) {
                Text(stringResource(choice.labelRes), style = AppTheme.type.body)
            }
        }
    }
}
