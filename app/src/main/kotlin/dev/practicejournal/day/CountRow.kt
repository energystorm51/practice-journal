package dev.practicejournal.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.practicejournal.R
import dev.practicejournal.components.unitRes
import dev.practicejournal.core.goals.model.GoalLimits
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.theme.AppTheme
import dev.practicejournal.theme.outlinedFieldColors

internal const val COUNT_BOX_TAG = "count_box"
internal const val CHECKBOX_TAG = "count_checkbox"

/** Room for five digits, the most a count can have. */
private val CountBoxWidth = 96.dp

/**
 * One goal on one day: its name, a number box, "/ target unit" and a checkbox, kept in step
 * (spec §3.2). Typing reports the text; ticking reports a tick; unticking asks the parent,
 * which opens the dialog. The box keeps its own text while you type, so the cursor doesn't
 * jump when the database answers, and takes [count] whenever the two disagree.
 */
@Composable
fun CountRow(
    name: String,
    type: PracticeType,
    count: Int,
    target: Int,
    done: Boolean,
    onCountTyped: (String) -> Unit,
    onTick: () -> Unit,
    onUntick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var field by remember { mutableStateOf(TextFieldValue(count.toString())) }
    LaunchedEffect(count) {
        if ((field.text.toIntOrNull() ?: 0) != count) field = TextFieldValue(count.toString())
    }
    // Tapping the box selects the whole number, so typing replaces it rather than adding
    // a digit beside it (tapping "0" and typing 5 must give 5, never 50).
    var selectAll by remember { mutableStateOf(false) }
    LaunchedEffect(selectAll) {
        if (selectAll) {
            field = field.copy(selection = TextRange(0, field.text.length))
            selectAll = false
        }
    }
    val countLabel = stringResource(R.string.day_count_for, name)
    val doneLabel = stringResource(R.string.day_done_for, name)

    Row(
        modifier.fillMaxWidth().heightIn(min = AppTheme.spacing.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.s),
    ) {
        Text(name, style = AppTheme.type.body, color = AppTheme.colors.textPrimary, modifier = Modifier.weight(1f))
        OutlinedTextField(
            value = field,
            onValueChange = { new ->
                val digits = new.text.trim()
                if (digits.all { it in '0'..'9' }) {
                    // Drop leading zeros: "05" means 5. A lone "0" stays.
                    val text = digits.trimStart('0').ifEmpty { if (digits.isEmpty()) "" else "0" }
                    if (text.length <= GoalLimits.MAX_COUNT.toString().length) {
                        val changed = text != field.text
                        field = new.copy(text = text, selection = if (text == digits) new.selection else TextRange(text.length))
                        if (changed) onCountTyped(text)
                    }
                }
            },
            singleLine = true,
            textStyle = AppTheme.type.body.copy(textAlign = TextAlign.End),
            shape = AppTheme.shapes.cell,
            colors = outlinedFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .width(CountBoxWidth)
                .onFocusChanged { if (it.isFocused) selectAll = true }
                .testTag(COUNT_BOX_TAG)
                .semantics { contentDescription = countLabel },
        )
        Text(
            stringResource(R.string.day_of_target, target, stringResource(type.unitRes)),
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
        )
        Checkbox(
            checked = done,
            onCheckedChange = { checked -> if (checked) onTick() else onUntick() },
            colors = CheckboxDefaults.colors(
                checkedColor = AppTheme.colors.accent,
                checkmarkColor = AppTheme.colors.onAccent,
                uncheckedColor = AppTheme.colors.statusRecorded,
            ),
            modifier = Modifier.testTag(CHECKBOX_TAG).semantics { contentDescription = doneLabel },
        )
    }
}
