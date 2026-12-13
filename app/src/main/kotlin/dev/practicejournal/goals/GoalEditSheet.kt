package dev.practicejournal.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import dev.practicejournal.R
import dev.practicejournal.components.nameRes
import dev.practicejournal.components.unitRes
import dev.practicejournal.core.goals.model.GoalLimits
import dev.practicejournal.core.goals.model.GoalProblem
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.theme.AppTheme
import dev.practicejournal.theme.outlinedFieldColors

/** The add or edit sheet: type (only when adding), name and daily target with its unit (spec §4.4). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalEditSheet(
    editor: GoalEditor,
    onTypeChange: (PracticeType) -> Unit,
    onNameChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = AppTheme.spacing
    val adding = editor.goalId == null
    val problems = if (editor.showProblems) editor.problems else emptySet()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppTheme.colors.surface,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = spacing.screenEdge).padding(bottom = spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.l),
        ) {
            Text(
                stringResource(if (adding) R.string.goals_sheet_add_title else R.string.goals_sheet_edit_title),
                style = AppTheme.type.titleDate,
                color = AppTheme.colors.textPrimary,
            )

            if (adding) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
                    Text(stringResource(R.string.goals_field_type), style = AppTheme.type.label, color = AppTheme.colors.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                        PracticeType.entries.forEach { type ->
                            FilterChip(
                                selected = editor.type == type,
                                onClick = { onTypeChange(type) },
                                label = { Text(stringResource(type.nameRes)) },
                                shape = AppTheme.shapes.pill,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = editor.name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.goals_field_name)) },
                singleLine = true,
                isError = GoalProblem.NAME_MISSING in problems || GoalProblem.NAME_TOO_LONG in problems,
                supportingText = when {
                    GoalProblem.NAME_MISSING in problems -> { { Text(stringResource(R.string.goals_error_name_missing)) } }
                    GoalProblem.NAME_TOO_LONG in problems -> { { Text(stringResource(R.string.goals_error_name_too_long, GoalLimits.MAX_NAME_LENGTH)) } }
                    else -> null
                },
                colors = outlinedFieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = editor.targetText,
                onValueChange = onTargetChange,
                label = { Text(stringResource(R.string.goals_field_target)) },
                suffix = { Text(stringResource(editor.type.unitRes)) },
                singleLine = true,
                isError = GoalProblem.TARGET_INVALID in problems,
                supportingText = if (GoalProblem.TARGET_INVALID in problems) {
                    { Text(stringResource(R.string.goals_error_target, 1, GoalLimits.MAX_COUNT)) }
                } else {
                    null
                },
                colors = outlinedFieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (adding) {
                    Row {}
                } else {
                    TextButton(onClick = onDelete) {
                        Text(stringResource(R.string.goals_delete), color = AppTheme.colors.statusMissing)
                    }
                }
                Button(onClick = onSave, shape = AppTheme.shapes.pill) { Text(stringResource(R.string.common_save)) }
            }
        }
    }
}
