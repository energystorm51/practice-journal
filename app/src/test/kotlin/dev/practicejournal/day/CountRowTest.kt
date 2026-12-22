package dev.practicejournal.day

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The count and the checkbox stay in step (spec §3.2). The host stands in for the ViewModel:
 * [draft] is null outside edit mode, and while editing the row shows what the box means.
 */
private const val SCREEN_TAG = "screen"

@RunWith(RobolectricTestRunner::class)
class CountRowTest {

    @get:Rule val compose = createComposeRule()

    private var count by mutableIntStateOf(0)
    private var draft by mutableStateOf<String?>(null)
    private var untickAsked by mutableStateOf(false)
    private val target = 21

    private fun show(start: Int, editing: Boolean = false) {
        count = start
        draft = if (editing) start.toString() else null
        compose.setContent {
            AppTheme {
                // Stands in for the day screen, which clears focus when you tap off the box.
                val holder = rememberFocusHolder()
                val shown = draft?.let { it.toIntOrNull() ?: 0 } ?: count
                Column(Modifier.fillMaxSize().holdsFocus(holder).testTag(SCREEN_TAG)) {
                    CountRow(
                        name = "大悲咒",
                        type = PracticeType.NIANJING,
                        count = shown,
                        target = target,
                        done = shown >= target,
                        draft = draft,
                        onDraftTyped = { draft = it },
                        onTick = { count = target },
                        onUntick = { untickAsked = true },
                        onDone = holder::release,
                    )
                }
            }
        }
    }

    @Test fun `outside edit mode the count is plain text`() {
        show(7)
        compose.onNodeWithTag(COUNT_TEXT_TAG).assertTextEquals("7")
        compose.onNodeWithTag(COUNT_BOX_TAG).assertDoesNotExist()
    }

    @Test fun `ticking sets the count to the target`() {
        show(4)
        compose.onNodeWithTag(CHECKBOX_TAG).performClick()
        compose.onNodeWithTag(COUNT_TEXT_TAG).assertTextEquals("21")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOn()
    }

    @Test fun `unticking asks first and stays ticked`() {
        show(21)
        compose.onNodeWithTag(CHECKBOX_TAG).performClick()
        assertEquals(true, untickAsked)
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOn()
        compose.onNodeWithTag(COUNT_TEXT_TAG).assertTextEquals("21")
    }

    @Test fun `in edit mode the count is a box and the checkbox can't be used`() {
        show(7, editing = true)
        compose.onNodeWithTag(COUNT_BOX_TAG).assertTextEquals("7")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsNotEnabled()
    }

    @Test fun `typing the target ticks the checkbox`() {
        show(0, editing = true)
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("21")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOn()
        assertEquals(0, count)
    }

    @Test fun `typing below the target unticks`() {
        show(21, editing = true)
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("3")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOff()
    }

    @Test fun `leading zeros are dropped`() {
        show(0, editing = true)
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("05")
        compose.onNodeWithTag(COUNT_BOX_TAG).assertTextEquals("5")
    }

    @Test fun `letters are ignored`() {
        show(4, editing = true)
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("4a")
        compose.onNodeWithTag(COUNT_BOX_TAG).assertTextEquals("4")
    }

    @Test fun `the box is compact`() {
        show(0, editing = true)
        val box = compose.onNodeWithTag(COUNT_BOX_TAG).getUnclippedBoundsInRoot()
        assertTrue("height ${(box.bottom - box.top)}", (box.bottom - box.top) <= 40.dp)
        assertTrue("width ${(box.right - box.left)}", (box.right - box.left) <= 72.dp)
    }

    @Test fun `tapping off the box lets it go`() {
        show(0, editing = true)
        compose.onNodeWithTag(COUNT_BOX_TAG).performClick().assertIsFocused()
        compose.onNodeWithTag(SCREEN_TAG).performTouchInput { click(bottomCenter - Offset(0f, 20f)) }
        compose.onNodeWithTag(COUNT_BOX_TAG).assertIsNotFocused()
    }

    @Test fun `Done on the keyboard lets the box go`() {
        show(0, editing = true)
        compose.onNodeWithTag(COUNT_BOX_TAG).performClick().assertIsFocused()
        compose.onNodeWithTag(COUNT_BOX_TAG).performImeAction()
        compose.onNodeWithTag(COUNT_BOX_TAG).assertIsNotFocused()
    }

    // Quick edit (spec §3.2). The host stands in for the ViewModel: a double-tap opens a box
    // on this row, 完成 saves it, and ↶ puts the old count back.
    private var quick by mutableStateOf<String?>(null)

    private fun showQuick(start: Int) {
        count = start
        compose.setContent {
            AppTheme {
                val shown = quick?.let { it.toIntOrNull() ?: 0 } ?: count
                CountRow(
                    name = "大悲咒",
                    type = PracticeType.NIANJING,
                    count = shown,
                    target = target,
                    done = shown >= target,
                    draft = quick,
                    undoTo = if (quick != null) count else null,
                    onDraftTyped = { quick = it },
                    onTick = { count = target },
                    onUntick = { untickAsked = true },
                    onDone = { count = quick?.toIntOrNull() ?: 0; quick = null },
                    onDoubleTap = { quick = count.toString() },
                    onUndo = { quick = null },
                )
            }
        }
    }

    @Test fun `double-tapping the count opens a box on that row, focused`() {
        showQuick(7)
        compose.onNodeWithTag(COUNT_TEXT_TAG).performTouchInput { doubleClick() }
        compose.onNodeWithTag(COUNT_BOX_TAG).assertTextEquals("7").assertIsFocused()
    }

    @Test fun `a single tap on the count does nothing`() {
        showQuick(7)
        compose.onNodeWithTag(COUNT_TEXT_TAG).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithTag(COUNT_BOX_TAG).assertDoesNotExist()
    }

    @Test fun `while open, the checkbox gives way to undo with the old count`() {
        showQuick(7)
        compose.onNodeWithTag(COUNT_TEXT_TAG).performTouchInput { doubleClick() }
        compose.onNodeWithTag(CHECKBOX_TAG).assertDoesNotExist()
        compose.onNodeWithContentDescription("撤销，改回 7").assertExists()
    }

    @Test fun `undo puts the old count back`() {
        showQuick(7)
        compose.onNodeWithTag(COUNT_TEXT_TAG).performTouchInput { doubleClick() }
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("30")
        compose.onNodeWithTag(UNDO_TAG).performClick()
        compose.onNodeWithTag(COUNT_TEXT_TAG).assertTextEquals("7")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOff()
    }

    @Test fun `Done on the keyboard saves the quick edit`() {
        showQuick(7)
        compose.onNodeWithTag(COUNT_TEXT_TAG).performTouchInput { doubleClick() }
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("30")
        compose.onNodeWithTag(COUNT_BOX_TAG).performImeAction()
        compose.onNodeWithTag(COUNT_TEXT_TAG).assertTextEquals("30")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOn()
    }

    @Test fun `the tick beside undo saves the quick edit`() {
        showQuick(7)
        compose.onNodeWithTag(COUNT_TEXT_TAG).performTouchInput { doubleClick() }
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("30")
        compose.onNodeWithTag(UNDO_TAG).assertExists()
        compose.onNodeWithContentDescription("保存").performClick()
        compose.onNodeWithTag(COUNT_BOX_TAG).assertDoesNotExist()
        compose.onNodeWithTag(COUNT_TEXT_TAG).assertTextEquals("30")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOn()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test fun `TalkBack can open the box without a double-tap`() {
        showQuick(7)
        compose.onNodeWithTag(COUNT_TEXT_TAG).performCustomAccessibilityActionWithLabel("编辑完成数")
        compose.onNodeWithTag(COUNT_BOX_TAG).assertTextEquals("7")
    }
}
