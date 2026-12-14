package dev.practicejournal.day

import androidx.compose.foundation.BorderStroke
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import dev.practicejournal.navigation.LeaveGuard
import dev.practicejournal.theme.textButtonColors
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.practicejournal.R
import dev.practicejournal.components.dateWithWeekday
import dev.practicejournal.components.nameRes
import dev.practicejournal.components.unitRes
import dev.practicejournal.core.days.model.GoalGroup
import dev.practicejournal.theme.AppTheme
import java.time.LocalDate

/** One day: its date, the progress ring and each due goal's count (spec §4.2). */
@Composable
fun DayScreen(
    onOpenDay: (LocalDate) -> Unit,
    onBackToMonth: () -> Unit,
    leaveGuard: LeaveGuard,
    modifier: Modifier = Modifier,
    viewModel: DayViewModel = viewModel(factory = DayViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = rememberFocusHolder()
    // Leaving the screen (another day, another tab, Back) takes the cursor away at once,
    // instead of leaving it blinking while the screen fades out.
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { focus.release() }

    // A way out of edit mode waiting on 放弃修改？. Null when nothing is being asked.
    var pendingLeave by remember { mutableStateOf<(() -> Unit)?>(null) }
    val leaveEdit: (then: () -> Unit) -> Unit = { then ->
        focus.release()
        if (state.hasChanges) {
            pendingLeave = then
        } else {
            viewModel.onDiscard()
            then()
        }
    }
    // 取消, Back and the tabs all leave edit mode the same way (spec §3.2).
    BackHandler(enabled = state.editing) { leaveEdit {} }
    leaveGuard.Guard(active = state.editing, onLeave = leaveEdit)

    Column(
        modifier
            .fillMaxSize()
            .holdsFocus(focus)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppTheme.spacing.screenEdge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.l),
    ) {
        if (state.editing) {
            EditBar(
                canSave = state.hasChanges,
                onCancel = { leaveEdit {} },
                onSave = { focus.release(); viewModel.onSave() },
            )
        } else {
            ViewBar(
                onBackToMonth = { focus.release(); onBackToMonth() },
                onEdit = viewModel::onEdit,
                canEdit = !state.loading && state.total > 0,
            )
        }
        DateTitle(
            date = state.date,
            canGoPrevious = !state.editing,
            canGoNext = state.canGoNext && !state.editing,
            onPrevious = { focus.release(); onOpenDay(state.date.minusDays(1)) },
            onNext = { focus.release(); onOpenDay(state.date.plusDays(1)) },
        )
        if (!state.loading) {
            ProgressRing(met = state.met, total = state.total, celebration = state.celebration)
            state.groups.forEach { group ->
                GoalGroupCard(
                    group = group,
                    drafts = state.drafts,
                    onDone = focus::release,
                    onDraftTyped = viewModel::onDraftTyped,
                    onTick = viewModel::onTick,
                    onUntick = viewModel::onUntick,
                )
            }
        }
    }

    state.untick?.let { open ->
        UntickDialog(
            name = open.goal.name,
            target = open.goal.target,
            unit = stringResource(open.goal.type.unitRes),
            error = open.error,
            onConfirm = viewModel::onUntickConfirm,
            onCancel = viewModel::onUntickCancel,
        )
    }

    pendingLeave?.let { go ->
        DiscardDialog(
            onDiscard = {
                pendingLeave = null
                viewModel.onDiscard()
                go()
            },
            onKeepEditing = { pendingLeave = null },
        )
    }
}

/** Outside edit mode: "‹ 日历" back to the month on the left, ✎ on the right. */
@Composable
private fun ViewBar(onBackToMonth: () -> Unit, onEdit: () -> Unit, canEdit: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = AppTheme.spacing.s),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // For anyone who doesn't think of the Back gesture.
        Row(
            Modifier
                .clip(AppTheme.shapes.pill)
                .clickable(onClick = onBackToMonth)
                .heightIn(min = AppTheme.spacing.minTouchTarget)
                .padding(end = AppTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_chevron_left), contentDescription = null, tint = AppTheme.colors.accentText)
            Text(stringResource(R.string.day_back_to_calendar), style = AppTheme.type.label, color = AppTheme.colors.accentText)
        }
        if (canEdit) {
            IconButton(onClick = onEdit) {
                Box(
                    Modifier
                        .size(EditButtonSize)
                        .border(EditButtonBorder, AppTheme.colors.accentText, AppTheme.shapes.pill),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_edit),
                        contentDescription = stringResource(R.string.day_edit),
                        tint = AppTheme.colors.accentText,
                        modifier = Modifier.size(EditIconSize),
                    )
                }
            }
        }
    }
}

/** In edit mode: 取消, the title, and 保存 once something has changed. */
@Composable
private fun EditBar(canSave: Boolean, onCancel: () -> Unit, onSave: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = AppTheme.spacing.s)
            .heightIn(min = AppTheme.spacing.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(onClick = onCancel, colors = textButtonColors()) { Text(stringResource(R.string.common_cancel)) }
        Text(stringResource(R.string.day_edit), style = AppTheme.type.body, color = AppTheme.colors.textPrimary)
        Button(onClick = onSave, enabled = canSave, shape = AppTheme.shapes.pill) {
            Text(stringResource(R.string.common_save))
        }
    }
}

/** 放弃修改？ when leaving edit mode with changes. Only 放弃 drops them. */
@Composable
private fun DiscardDialog(onDiscard: () -> Unit, onKeepEditing: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeepEditing,
        containerColor = AppTheme.colors.surface,
        title = { Text(stringResource(R.string.day_discard_title)) },
        text = { Text(stringResource(R.string.day_discard_message), style = AppTheme.type.body) },
        confirmButton = {
            TextButton(onClick = onDiscard, colors = textButtonColors()) { Text(stringResource(R.string.day_discard_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onKeepEditing, colors = textButtonColors()) { Text(stringResource(R.string.day_discard_keep)) }
        },
    )
}

private val EditButtonSize = 36.dp
private val EditButtonBorder = 1.5.dp
private val EditIconSize = 18.dp

@Composable
private fun DateTitle(
    date: LocalDate,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrevious, enabled = canGoPrevious) {
            Icon(
                painterResource(R.drawable.ic_chevron_left),
                stringResource(R.string.day_previous),
                tint = if (canGoPrevious) AppTheme.colors.textPrimary else AppTheme.colors.border,
            )
        }
        Text(dateWithWeekday(date), style = AppTheme.type.titleDate, color = AppTheme.colors.textPrimary)
        IconButton(onClick = onNext, enabled = canGoNext) {
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                stringResource(R.string.day_next),
                tint = if (canGoNext) AppTheme.colors.textPrimary else AppTheme.colors.border,
            )
        }
    }
}

@Composable
private fun GoalGroupCard(
    group: GoalGroup,
    drafts: Map<Long, String>?,
    onDraftTyped: (Long, String) -> Unit,
    onTick: (Long) -> Unit,
    onUntick: (Long) -> Unit,
    onDone: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            stringResource(group.type.nameRes),
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
            modifier = Modifier.padding(bottom = AppTheme.spacing.s),
        )
        Surface(
            shape = AppTheme.shapes.card,
            color = AppTheme.colors.surface,
            border = BorderStroke(DividerDefaults.Thickness, AppTheme.colors.border),
        ) {
            Column {
                group.goals.forEachIndexed { i, goal ->
                    if (i > 0) HorizontalDivider(color = AppTheme.colors.border)
                    CountRow(
                        name = goal.name,
                        type = goal.type,
                        count = goal.count,
                        target = goal.target,
                        done = goal.done,
                        draft = drafts?.get(goal.goalId),
                        onDraftTyped = { onDraftTyped(goal.goalId, it) },
                        onTick = { onTick(goal.goalId) },
                        onUntick = { onUntick(goal.goalId) },
                        onDone = onDone,
                        modifier = Modifier.padding(horizontal = AppTheme.spacing.l, vertical = AppTheme.spacing.s),
                    )
                }
            }
        }
    }
}
