package dev.practicejournal.theme

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable

/*
 * Material colours some text with `primary`, which is our gold `accent`. Gold is never used
 * for text (spec §4.7), so these swap that text to `accentText`. Use them instead of the
 * Material defaults.
 */

/** For TextButton: dialog actions such as 取消. */
@Composable
fun textButtonColors(): ButtonColors = ButtonDefaults.textButtonColors(contentColor = AppTheme.colors.accentText)

/** For OutlinedTextField: the focused label is text, so it can't be gold; the border can. */
@Composable
fun outlinedFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedLabelColor = AppTheme.colors.accentText,
    focusedSuffixColor = AppTheme.colors.textSecondary,
    unfocusedSuffixColor = AppTheme.colors.textSecondary,
)

/** For SegmentedButton (外观): the chosen label is gold-coloured text, so it uses accentText on accentContainer. */
@Composable
fun segmentedButtonColors(): SegmentedButtonColors = SegmentedButtonDefaults.colors(
    activeContainerColor = AppTheme.colors.accentContainer,
    activeContentColor = AppTheme.colors.accentText,
    activeBorderColor = AppTheme.colors.accent,
    inactiveContainerColor = AppTheme.colors.surface,
    inactiveContentColor = AppTheme.colors.textPrimary,
    inactiveBorderColor = AppTheme.colors.border,
)
