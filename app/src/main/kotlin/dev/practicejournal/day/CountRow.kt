package dev.practicejournal.day

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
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
internal const val UNDO_TAG = "count_undo"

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
 *
 * Quick edit: [onDoubleTap], when given, opens a box on this row alone. While it's open
 * [undoTo] is the saved count, and the checkbox gives way to ↶ and that count ([onUndo]), then
 * a ✓ that saves like the Done key ([onDone]); the box takes the focus as it opens. [locked] disables the checkbox while another row is open.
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
    undoTo: Int? = null,
    onUndo: () -> Unit = {},
    onDoubleTap: (() -> Unit)? = null,
    locked: Boolean = false,
) {
    val doneLabel = stringResource(R.string.day_done_for, name)
    val editLabel = stringResource(R.string.day_edit)
    // The listener outlives recompositions, so a double-tap isn't cut short between its taps.
    val latestDoubleTap by rememberUpdatedState(onDoubleTap)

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
                modifier = Modifier
                    .testTag(COUNT_TEXT_TAG)
                    .then(
                        if (onDoubleTap == null) Modifier else Modifier
                            // A single tap must do nothing, so only the double-tap is listened for.
                            .pointerInput(Unit) { detectTapGestures(onDoubleTap = { latestDoubleTap?.invoke() }) }
                            // TalkBack double-taps to activate, so it gets the same thing as an action.
                            .semantics {
                                customActions = listOf(CustomAccessibilityAction(editLabel) { onDoubleTap(); true })
                            },
                    ),
            )
        } else {
            CountBox(
                name = name,
                text = draft,
                onTyped = onDraftTyped,
                onDone = onDone,
                focusOnOpen = undoTo != null,
                modifier = Modifier.testTag(COUNT_BOX_TAG),
            )
        }
        Text(
            stringResource(R.string.day_of_target, target, stringResource(type.unitRes)),
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
        )
        if (undoTo != null) {
            // One group, so the row's own spacing doesn't take room from the name.
            Row(verticalAlignment = Alignment.CenterVertically) {
                UndoButton(undoTo, onUndo)
                SaveButton(onDone)
            }
            return@Row
        }
        Checkbox(
            checked = done,
            onCheckedChange = { checked -> if (checked) onTick() else onUntick() },
            enabled = draft == null && !locked,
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

/** Quick edit's ↶: the old count, put back by a tap. Grey, so it reads as a way back, not a tick. */
@Composable
private fun UndoButton(saved: Int, onUndo: () -> Unit) {
    val label = stringResource(R.string.day_quick_undo, saved)
    TextButton(
        onClick = onUndo,
        contentPadding = PaddingValues(horizontal = AppTheme.spacing.s),
        modifier = Modifier
            .testTag(UNDO_TAG)
            .heightIn(min = AppTheme.spacing.minTouchTarget)
            .semantics(mergeDescendants = true) { contentDescription = label },
    ) {
        Icon(
            painterResource(R.drawable.ic_undo),
            contentDescription = null,
            tint = AppTheme.colors.textSecondary,
            modifier = Modifier.size(UndoIconSize),
        )
        Text(
            saved.toString(),
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
            modifier = Modifier.padding(start = AppTheme.spacing.xs),
        )
    }
}

/** Quick edit's ✓, where the checkbox was: saves the typed count, like the keyboard's Done key. */
@Composable
private fun SaveButton(onSave: () -> Unit) {
    IconButton(onClick = onSave) {
        Icon(
            painterResource(R.drawable.ic_check),
            contentDescription = stringResource(R.string.common_save),
            tint = AppTheme.colors.accentText,
        )
    }
}

private val UndoIconSize = 18.dp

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
    focusOnOpen: Boolean = false,
) {
    var field by remember { mutableStateOf(TextFieldValue(text)) }
    // A quick edit's box opens ready to type: focused, which selects the number and opens the keyboard.
    val opener = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (focusOnOpen) opener.requestFocus()
    }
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
            .focusRequester(opener)
            .onFocusChanged { if (it.isFocused) selectAll = true }
            .semantics { contentDescription = countLabel },
    )
}
