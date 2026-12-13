package dev.practicejournal.day

import androidx.compose.foundation.BorderStroke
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
    modifier: Modifier = Modifier,
    viewModel: DayViewModel = viewModel(factory = DayViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = rememberFocusHolder()
    // Leaving the screen (another day, another tab, Back) takes the cursor away at once,
    // instead of leaving it blinking while the screen fades out.
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { focus.release() }

    Column(
        modifier
            .fillMaxSize()
            .holdsFocus(focus)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppTheme.spacing.screenEdge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.l),
    ) {
        BackToMonth(onClick = { focus.release(); onBackToMonth() })
        DateTitle(
            date = state.date,
            canGoNext = state.canGoNext,
            onPrevious = { focus.release(); onOpenDay(state.date.minusDays(1)) },
            onNext = { focus.release(); onOpenDay(state.date.plusDays(1)) },
        )
        if (!state.loading) {
            ProgressRing(met = state.met, total = state.total)
            state.groups.forEach { group ->
                GoalGroupCard(
                    group = group,
                    onDone = focus::release,
                    onCountTyped = viewModel::onCountTyped,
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
}

/** "‹ 日历": back to the month, for anyone who doesn't think of the Back gesture. */
@Composable
private fun BackToMonth(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = AppTheme.spacing.s),
    ) {
        Row(
            Modifier
                .clip(AppTheme.shapes.pill)
                .clickable(onClick = onClick)
                .heightIn(min = AppTheme.spacing.minTouchTarget)
                .padding(end = AppTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_chevron_left), contentDescription = null, tint = AppTheme.colors.accentText)
            Text(stringResource(R.string.day_back_to_calendar), style = AppTheme.type.label, color = AppTheme.colors.accentText)
        }
    }
}

@Composable
private fun DateTitle(date: LocalDate, canGoNext: Boolean, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(painterResource(R.drawable.ic_chevron_left), stringResource(R.string.day_previous), tint = AppTheme.colors.textPrimary)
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
    onCountTyped: (Long, String) -> Unit,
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
                        onCountTyped = { onCountTyped(goal.goalId, it) },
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
