package dev.practicejournal.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.practicejournal.R
import dev.practicejournal.components.LotusIcon
import dev.practicejournal.components.dateWithWeekday
import dev.practicejournal.components.monthTitle
import dev.practicejournal.theme.AppTheme
import java.time.LocalDate

private val MarkSize = 18.dp
private val DotSize = 6.dp
private val TodayOutline = 2.dp

/** 日历, the home screen: the month, the streak and 本月圆满 N 天 (spec §4.1). */
@Composable
fun CalendarScreen(
    onOpenDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = viewModel(factory = CalendarViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.loading) return
    val spacing = AppTheme.spacing

    Column(modifier.fillMaxSize().padding(horizontal = spacing.screenEdge).padding(bottom = spacing.m)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = spacing.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = viewModel::onPreviousMonth) {
                Icon(painterResource(R.drawable.ic_chevron_left), stringResource(R.string.calendar_previous_month), tint = AppTheme.colors.textPrimary)
            }
            Text(monthTitle(state.month), style = AppTheme.type.displayMonth, color = AppTheme.colors.textPrimary)
            IconButton(onClick = viewModel::onNextMonth, enabled = state.canGoNext) {
                Icon(
                    painterResource(R.drawable.ic_chevron_right),
                    stringResource(R.string.calendar_next_month),
                    tint = if (state.canGoNext) AppTheme.colors.textPrimary else AppTheme.colors.border,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.calendar_streak, state.streak), style = AppTheme.type.label, color = AppTheme.colors.accentText)
            LotusIcon(Modifier.padding(start = spacing.xs).size(MarkSize))
        }

        Row(Modifier.fillMaxWidth().padding(bottom = spacing.xs)) {
            stringArrayResource(R.array.calendar_weekdays_short).forEach {
                Text(it, style = AppTheme.type.label, color = AppTheme.colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }

        val blanks = leadingBlanks(state.month)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            repeat(weekRows(state.month)) { row ->
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    repeat(7) { column ->
                        val cell = state.cells.getOrNull(row * 7 + column - blanks)
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            if (cell != null) DayCellView(cell, onOpen = { onOpenDay(cell.date) })
                        }
                    }
                }
            }
        }

        Text(
            stringResource(R.string.calendar_month_lotus, state.monthLotus),
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
            modifier = Modifier.padding(top = spacing.m),
        )
    }
}

@Composable
private fun DayCellView(cell: DayCell, onOpen: () -> Unit) {
    val label = dateWithWeekday(cell.date)
    Surface(
        onClick = onOpen,
        enabled = cell.canOpen,
        shape = AppTheme.shapes.cell,
        color = AppTheme.colors.surface,
        border = if (cell.isToday) {
            BorderStroke(TodayOutline, AppTheme.colors.accent)
        } else {
            BorderStroke(DividerDefaults.Thickness, AppTheme.colors.border)
        },
        modifier = Modifier.fillMaxSize().semantics { contentDescription = label },
    ) {
        Column(
            Modifier.padding(vertical = AppTheme.spacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                cell.date.dayOfMonth.toString(),
                style = AppTheme.type.body,
                color = if (cell.canOpen) AppTheme.colors.textPrimary else AppTheme.colors.textSecondary,
            )
            when (val mark = cell.mark) {
                CellMark.Lotus -> LotusIcon(Modifier.size(MarkSize))
                is CellMark.Today -> Text(
                    stringResource(R.string.calendar_today_progress, mark.met, mark.total),
                    style = AppTheme.type.label,
                    color = AppTheme.colors.textPrimary,
                )
                CellMark.MissedDot -> Box(Modifier.size(DotSize).background(AppTheme.colors.statusRecorded, AppTheme.shapes.pill))
                CellMark.Nothing -> Spacer(Modifier.size(MarkSize))
            }
        }
    }
}
