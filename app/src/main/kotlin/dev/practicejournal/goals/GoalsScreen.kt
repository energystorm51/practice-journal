package dev.practicejournal.goals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.practicejournal.R
import dev.practicejournal.components.nameRes
import dev.practicejournal.components.unitRes
import dev.practicejournal.core.goals.model.Goal
import dev.practicejournal.theme.AppTheme
import dev.practicejournal.theme.textButtonColors

/** 功课: goals grouped by type, with + 添加 (spec §4.4). */
@Composable
fun GoalsScreen(modifier: Modifier = Modifier, viewModel: GoalsViewModel = viewModel(factory = GoalsViewModel.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    GoalsContent(state, onAdd = viewModel::onAdd, onEdit = viewModel::onEdit, modifier = modifier)

    state.editor?.let { editor ->
        GoalEditSheet(
            editor = editor,
            onTypeChange = viewModel::onTypeChange,
            onNameChange = viewModel::onNameChange,
            onTargetChange = viewModel::onTargetChange,
            onSave = viewModel::onSave,
            onDelete = viewModel::onDelete,
            onDismiss = viewModel::onDismissSheet,
        )
    }
    state.confirmDelete?.let { goal ->
        AlertDialog(
            onDismissRequest = viewModel::onDeleteCancel,
            title = { Text(stringResource(R.string.goals_delete_title, goal.name)) },
            text = { Text(stringResource(R.string.goals_delete_message)) },
            confirmButton = {
                TextButton(onClick = viewModel::onDeleteConfirm) {
                    Text(stringResource(R.string.goals_delete), color = AppTheme.colors.statusMissing)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDeleteCancel, colors = textButtonColors()) { Text(stringResource(R.string.common_cancel)) }
            },
        )
    }
}

@Composable
private fun GoalsContent(state: GoalsUiState, onAdd: () -> Unit, onEdit: (Goal) -> Unit, modifier: Modifier = Modifier) {
    val spacing = AppTheme.spacing
    Column(modifier.fillMaxSize().padding(horizontal = spacing.screenEdge)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = spacing.l),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.goals_title), style = AppTheme.type.displayMonth, color = AppTheme.colors.textPrimary)
            Button(onClick = onAdd, shape = AppTheme.shapes.pill) { Text(stringResource(R.string.goals_add)) }
        }
        when {
            state.loading -> Unit
            state.groups.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    stringResource(R.string.goals_empty),
                    style = AppTheme.type.body,
                    color = AppTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(spacing.l),
                contentPadding = PaddingValues(bottom = spacing.xl),
            ) {
                items(state.groups, key = { it.type }) { group -> GoalGroupCard(group, onEdit) }
            }
        }
    }
}

@Composable
private fun GoalGroupCard(group: GoalsGroup, onEdit: (Goal) -> Unit) {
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
                group.goals.forEachIndexed { i, goal ->
                    if (i > 0) HorizontalDivider(color = AppTheme.colors.border)
                    GoalRow(goal, onClick = { onEdit(goal) })
                }
            }
        }
    }
}

@Composable
private fun GoalRow(goal: Goal, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = AppTheme.spacing.minTouchTarget)
            .clickable(onClick = onClick)
            .padding(horizontal = AppTheme.spacing.l, vertical = AppTheme.spacing.m),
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
}
