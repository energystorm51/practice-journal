package dev.practicejournal.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import dev.practicejournal.R
import dev.practicejournal.theme.AppTheme
import dev.practicejournal.theme.outlinedFieldColors
import dev.practicejournal.theme.textButtonColors

internal const val UNTICK_FIELD_TAG = "untick_field"

/**
 * Unticking asks for the real count, which must be below the target (spec §3.2). Nothing is
 * saved until 保存; 取消 keeps the tick. [error] shows when the last try wasn't below the target.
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
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = AppTheme.colors.surface,
        title = { Text(stringResource(R.string.day_untick_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.m)) {
                Text(stringResource(R.string.day_untick_message, name, target, unit), style = AppTheme.type.body)
                OutlinedTextField(
                    value = text,
                    onValueChange = { new -> if (new.all { it in '0'..'9' }) text = new },
                    singleLine = true,
                    suffix = { Text(unit) },
                    isError = error,
                    supportingText = if (error) {
                        { Text(stringResource(R.string.day_untick_error, target)) }
                    } else {
                        null
                    },
                    colors = outlinedFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag(UNTICK_FIELD_TAG),
                )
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
