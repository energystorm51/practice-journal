package dev.practicejournal.settings

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.practicejournal.R
import dev.practicejournal.notify.SystemPage
import dev.practicejournal.notify.openSystemPage
import dev.practicejournal.notify.remindersAllowed
import dev.practicejournal.theme.AppTheme

/**
 * The first-run guide (spec §3.6): shown once, over whatever opens first, until 完成 or a
 * swipe closes it. Afterwards the same shortcuts stay in 设置.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderGuide(viewModel: ReminderGuideViewModel = viewModel(factory = ReminderGuideViewModel.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (!state.show) return
    val context = LocalContext.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onNotificationsChecked(remindersAllowed(context)) }
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // Android stops asking after two refusals; then the only way is its settings page.
        if (!granted) openSystemPage(context, SystemPage.NOTIFICATIONS)
        viewModel.onNotificationsChecked(remindersAllowed(context))
    }
    ModalBottomSheet(
        onDismissRequest = viewModel::onDone,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppTheme.colors.background,
    ) {
        ReminderGuideContent(
            notificationsAllowed = state.notificationsAllowed,
            onAllowNotifications = { askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS) },
            onOpenPage = { openSystemPage(context, it) },
            onDone = viewModel::onDone,
        )
    }
}

@Composable
internal fun ReminderGuideContent(
    notificationsAllowed: Boolean,
    onAllowNotifications: () -> Unit,
    onOpenPage: (SystemPage) -> Unit,
    onDone: () -> Unit,
) {
    val spacing = AppTheme.spacing
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenEdge)
            .padding(bottom = spacing.xl),
        verticalArrangement = Arrangement.spacedBy(spacing.m),
    ) {
        Text(stringResource(R.string.settings_guide_title), style = AppTheme.type.displayMonth, color = AppTheme.colors.textPrimary)
        Text(stringResource(R.string.settings_guide_intro), style = AppTheme.type.body, color = AppTheme.colors.textSecondary)
        Surface(
            shape = AppTheme.shapes.card,
            color = AppTheme.colors.surface,
            border = BorderStroke(DividerDefaults.Thickness, AppTheme.colors.border),
        ) {
            Column {
                GuideStep(1, R.string.settings_guide_notifications, done = notificationsAllowed) {
                    if (notificationsAllowed) {
                        Text(stringResource(R.string.settings_guide_allowed), style = AppTheme.type.label, color = AppTheme.colors.textSecondary)
                    } else {
                        StepButton(R.string.settings_guide_allow, onAllowNotifications)
                    }
                }
                HorizontalDivider(color = AppTheme.colors.border)
                GuideStep(2, R.string.settings_guide_autostart) {
                    StepButton(R.string.settings_guide_open) { onOpenPage(SystemPage.AUTOSTART) }
                }
                HorizontalDivider(color = AppTheme.colors.border)
                GuideStep(3, R.string.settings_guide_battery) {
                    StepButton(R.string.settings_guide_open) { onOpenPage(SystemPage.BATTERY) }
                }
            }
        }
        Button(onClick = onDone, shape = AppTheme.shapes.pill, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.settings_guide_done))
        }
        Text(
            stringResource(R.string.settings_guide_later),
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun GuideStep(number: Int, @StringRes label: Int, done: Boolean = false, action: @Composable () -> Unit) {
    val spacing = AppTheme.spacing
    Row(
        Modifier.fillMaxWidth().padding(spacing.l),
        horizontalArrangement = Arrangement.spacedBy(spacing.m),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.size(spacing.xl).background(AppTheme.colors.accentContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (done) stringResource(R.string.settings_guide_tick) else number.toString(),
                style = AppTheme.type.label,
                color = AppTheme.colors.accentText,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Text(stringResource(label), style = AppTheme.type.body, color = AppTheme.colors.textPrimary)
            action()
        }
    }
}

@Composable
private fun StepButton(@StringRes label: Int, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = AppTheme.shapes.pill,
        border = BorderStroke(DividerDefaults.Thickness, AppTheme.colors.accent),
    ) { Text(stringResource(label), color = AppTheme.colors.accentText) }
}
