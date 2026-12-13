package dev.practicejournal.day

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DividerDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.practicejournal.R
import dev.practicejournal.components.unitRes
import dev.practicejournal.core.goals.model.GoalLimits
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.theme.AppTheme

internal const val COUNT_BOX_TAG = "count_box"
internal const val COUNT_TEXT_TAG = "count_text"
internal const val CHECKBOX_TAG = "count_checkbox"

/** Room for five digits, the most a count can have, and no taller than the checkbox. */
private val CountBoxWidth = 68.dp
private val CountBoxHeight = 36.dp
private val CountBoxFocusedBorder = 2.dp

/**
 * One goal on one day: its name, its count, "/ target unit" and a checkbox, kept in step
 * (spec §3.2). Outside edit mode ([draft] is null) the count is text and the checkbox works:
 * ticking reports a tick, and unticking asks the parent, which opens the dialog. In edit mode
 * the count is a number box holding [draft], typing reports the new text, and the checkbox only
 * shows [done], which the parent works out from the box. [onDone] is the keyboard's Done key;
 * the screen takes the focus back (see [FocusHolder]).
 */
@Composable
fun CountRow(
    name: String,
    type: PracticeType,
    count: Int,
    target: Int,
    done: Boolean,
    draft: String?,
    onDraftTyped: (String) -> Unit,
    onTick: () -> Unit,
    onUntick: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val doneLabel = stringResource(R.string.day_done_for, name)

    Row(
        modifier.fillMaxWidth().heightIn(min = AppTheme.spacing.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.s),
    ) {
        Text(name, style = AppTheme.type.body, color = AppTheme.colors.textPrimary, modifier = Modifier.weight(1f))
        if (draft == null) {
            Text(
                count.toString(),
                style = AppTheme.type.body,
                color = AppTheme.colors.textPrimary,
                modifier = Modifier.testTag(COUNT_TEXT_TAG),
            )
        } else {
            CountBox(
                name = name,
                text = draft,
                onTyped = onDraftTyped,
                onDone = onDone,
                modifier = Modifier.testTag(COUNT_BOX_TAG),
            )
        }
        Text(
            stringResource(R.string.day_of_target, target, stringResource(type.unitRes)),
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
        )
        Checkbox(
            checked = done,
            onCheckedChange = { checked -> if (checked) onTick() else onUntick() },
            enabled = draft == null,
            colors = CheckboxDefaults.colors(
                checkedColor = AppTheme.colors.accent,
                checkmarkColor = AppTheme.colors.onAccent,
                uncheckedColor = AppTheme.colors.statusRecorded,
                // In edit mode the checkbox only mirrors the box: faded, but still showing the tick.
                disabledCheckedColor = AppTheme.colors.accent.copy(alpha = DisabledAlpha),
                disabledUncheckedColor = AppTheme.colors.statusRecorded.copy(alpha = DisabledAlpha),
            ),
            modifier = Modifier.testTag(CHECKBOX_TAG).semantics { contentDescription = doneLabel },
        )
    }
}

private const val DisabledAlpha = 0.5f

/**
 * The number box, in edit mode and in the untick dialog: room for five digits, centred, with
 * a faint 0 when empty, since blank means 0. It keeps its own text and cursor while you type,
 * and takes [text] whenever the two disagree. [error] draws the border in the error colour.
 */
@Composable
internal fun CountBox(
    name: String,
    text: String,
    onTyped: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    error: Boolean = false,
) {
    var field by remember { mutableStateOf(TextFieldValue(text)) }
    LaunchedEffect(text) {
        if (field.text != text) field = TextFieldValue(text)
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
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    BasicTextField(
        value = field,
        onValueChange = { new ->
            val digits = new.text.trim()
            if (digits.all { it in '0'..'9' }) {
                // Drop leading zeros: "05" means 5. A lone "0" stays.
                val text = digits.trimStart('0').ifEmpty { if (digits.isEmpty()) "" else "0" }
                if (text.length <= GoalLimits.MAX_COUNT.toString().length) {
                    val changed = text != field.text
                    field = new.copy(text = text, selection = if (text == digits) new.selection else TextRange(text.length))
                    if (changed) onTyped(text)
                }
            }
        },
        singleLine = true,
        textStyle = AppTheme.type.body.copy(color = AppTheme.colors.textPrimary, textAlign = TextAlign.Center),
        cursorBrush = SolidColor(AppTheme.colors.accentText),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        interactionSource = interaction,
        decorationBox = { inner ->
            Box(
                Modifier
                    .border(
                        width = if (focused || error) CountBoxFocusedBorder else DividerDefaults.Thickness,
                        color = when {
                            error -> AppTheme.colors.statusMissing
                            focused -> AppTheme.colors.accent
                            else -> AppTheme.colors.border
                        },
                        shape = AppTheme.shapes.cell,
                    )
                    .padding(horizontal = AppTheme.spacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                if (field.text.isEmpty()) {
                    Text(stringResource(R.string.day_count_blank), style = AppTheme.type.body, color = AppTheme.colors.statusRecorded)
                }
                inner()
            }
        },
        modifier = modifier
            .size(CountBoxWidth, CountBoxHeight)
            .onFocusChanged { if (it.isFocused) selectAll = true }
            .semantics { contentDescription = countLabel },
    )
}
