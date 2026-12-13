package dev.practicejournal.goals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.practicejournal.R
import dev.practicejournal.components.nameRes
import dev.practicejournal.components.unitRes
import dev.practicejournal.core.goals.model.Goal
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.theme.AppTheme

internal fun dragHandleTag(goalId: Long) = "goal_drag_handle_$goalId"

/** How far the dragged goal lifts off the card. */
private val DraggedElevation = 6.dp

/**
 * One type's goals in 功课 (spec §4.4). Tapping a goal opens it; dragging its handle moves it
 * within the card, and letting go reports the new order through [onReorder]. Screen readers get
 * 上移 and 下移 on the handle instead.
 */
@Composable
internal fun GoalGroupCard(
    group: GoalsGroup,
    onEdit: (Goal) -> Unit,
    onReorder: (PracticeType, List<Long>) -> Unit,
) {
    // The order on screen: the saved one, except while a drag is under way.
    var order by remember { mutableStateOf(group.goals) }
    var draggedId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val heights = remember { mutableStateMapOf<Long, Int>() }
    LaunchedEffect(group.goals) {
        if (draggedId == null) order = group.goals
    }
    val haptics = LocalHapticFeedback.current
    // A drag outlives recompositions, so it reads the latest saved order and callback.
    val saved by rememberUpdatedState(group)
    val latestOnReorder by rememberUpdatedState(onReorder)

    fun report(newOrder: List<Goal>) {
        if (newOrder.map { it.id } != saved.goals.map { it.id }) latestOnReorder(saved.type, newOrder.map { it.id })
    }

    fun dragBy(dy: Float) {
        val id = draggedId ?: return
        val position = dragTo(order.map { it.id }, id, dragOffset + dy, heights)
        if (position.order != order.map { it.id }) {
            val byId = order.associateBy { it.id }
            order = position.order.map { byId.getValue(it) }
        }
        dragOffset = position.offset
    }

    fun endDrag() {
        draggedId = null
        dragOffset = 0f
        report(order)
    }

    Column {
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
                order.forEachIndexed { i, goal ->
                    key(goal.id) {
                        if (i > 0) HorizontalDivider(color = AppTheme.colors.border)
                        val dragged = goal.id == draggedId
                        GoalRow(
                            goal = goal,
                            onClick = { onEdit(goal) },
                            moveUp = if (i > 0) ({ report(order.moved(i, i - 1)) }) else null,
                            moveDown = if (i < order.lastIndex) ({ report(order.moved(i, i + 1)) }) else null,
                            onDragStart = {
                                draggedId = goal.id
                                dragOffset = 0f
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onDrag = ::dragBy,
                            onDragEnd = ::endDrag,
                            modifier = Modifier
                                .onSizeChanged { heights[goal.id] = it.height }
                                .zIndex(if (dragged) 1f else 0f)
                                .graphicsLayer { translationY = if (dragged) dragOffset else 0f }
                                .then(if (dragged) Modifier.shadow(DraggedElevation, AppTheme.shapes.cell) else Modifier),
                        )
                    }
                }
            }
        }
    }
}

private fun List<Goal>.moved(from: Int, to: Int): List<Goal> = toMutableList().apply { add(to, removeAt(from)) }

/** A goal: tap its name to open it; dragging the handle on the right reports the drag. */
@Composable
private fun GoalRow(
    goal: Goal,
    onClick: () -> Unit,
    moveUp: (() -> Unit)?,
    moveDown: (() -> Unit)?,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The drag gesture outlives recompositions, so it calls whatever the latest callbacks are.
    val latestDragStart by rememberUpdatedState(onDragStart)
    val latestDrag by rememberUpdatedState(onDrag)
    val latestDragEnd by rememberUpdatedState(onDragEnd)
    val handleLabel = stringResource(R.string.goals_drag_handle, goal.name)
    val upLabel = stringResource(R.string.goals_move_up)
    val downLabel = stringResource(R.string.goals_move_down)
    Surface(color = AppTheme.colors.surface, modifier = modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .weight(1f)
                    .heightIn(min = AppTheme.spacing.minTouchTarget)
                    .clickable(onClick = onClick)
                    .padding(start = AppTheme.spacing.l, top = AppTheme.spacing.m, bottom = AppTheme.spacing.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(goal.name, style = AppTheme.type.body, color = AppTheme.colors.textPrimary, modifier = Modifier.weight(1f))
                Text(
                    stringResource(R.string.goals_daily_target, goal.target, stringResource(goal.type.unitRes)),
                    style = AppTheme.type.label,
                    color = AppTheme.colors.textSecondary,
                )
            }
            Box(
                Modifier
                    .pointerInput(goal.id) {
                        detectVerticalDragGestures(
                            onDragStart = { latestDragStart() },
                            onVerticalDrag = { change, dy ->
                                change.consume()
                                latestDrag(dy)
                            },
                            onDragEnd = { latestDragEnd() },
                            onDragCancel = { latestDragEnd() },
                        )
                    }
                    .size(AppTheme.spacing.minTouchTarget)
                    .testTag(dragHandleTag(goal.id))
                    .semantics {
                        contentDescription = handleLabel
                        customActions = listOfNotNull(
                            moveUp?.let { CustomAccessibilityAction(upLabel) { it(); true } },
                            moveDown?.let { CustomAccessibilityAction(downLabel) { it(); true } },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_drag_handle), contentDescription = null, tint = AppTheme.colors.textSecondary)
            }
        }
    }
}
