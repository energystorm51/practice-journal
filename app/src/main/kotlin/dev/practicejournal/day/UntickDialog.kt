package dev.practicejournal.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import dev.practicejournal.R
import dev.practicejournal.theme.AppTheme
import dev.practicejournal.theme.textButtonColors

internal const val UNTICK_FIELD_TAG = "untick_field"

/**
 * Unticking asks for the real count, which must be below the target (spec §3.2). Nothing is
 * saved until 保存 (or Done); 取消 keeps the tick. [error] shows when the last try wasn't below
 * the target. The box is the same as edit mode's, with "/ target unit" beside it.
 */
@Composable
fun UntickDialog(
    name: String,
    target: Int,
    unit: String,
    error: Boolean,
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = AppTheme.colors.surface,
        title = { Text(stringResource(R.string.day_untick_title)) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s),
            ) {
                Text(
                    stringResource(R.string.day_untick_message, name, target, unit),
                    style = AppTheme.type.body,
                    modifier = Modifier.fillMaxWidth().padding(bottom = AppTheme.spacing.s),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.s),
                ) {
                    CountBox(
                        name = name,
                        text = text,
                        onTyped = { text = it },
                        onDone = { onConfirm(text) },
                        error = error,
                        modifier = Modifier.focusRequester(focus).testTag(UNTICK_FIELD_TAG),
                    )
                    Text(
                        stringResource(R.string.day_of_target, target, unit),
                        style = AppTheme.type.label,
                        color = AppTheme.colors.textSecondary,
                    )
                }
                if (error) {
                    Text(
                        stringResource(R.string.day_untick_error, target),
                        style = AppTheme.type.label,
                        color = AppTheme.colors.statusMissing,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }, colors = textButtonColors()) {
                Text(stringResource(R.string.common_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel, colors = textButtonColors()) { Text(stringResource(R.string.common_cancel)) }
        },
    )
}
