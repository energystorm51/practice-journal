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
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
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

/** The number box and the checkbox stay in step (spec §3.2). The host stands in for the ViewModel. */
private const val SCREEN_TAG = "screen"

@RunWith(RobolectricTestRunner::class)
class CountRowTest {

    @get:Rule val compose = createComposeRule()

    private var count by mutableIntStateOf(0)
    private var untickAsked by mutableStateOf(false)
    private val target = 21

    private fun show(start: Int) {
        count = start
        compose.setContent {
            AppTheme {
                // Stands in for the day screen, which clears focus when you tap off the box.
                val holder = rememberFocusHolder()
                Column(Modifier.fillMaxSize().holdsFocus(holder).testTag(SCREEN_TAG)) {
                CountRow(
                    name = "大悲咒",
                    type = PracticeType.NIANJING,
                    count = count,
                    target = target,
                    done = count >= target,
                    onCountTyped = { text -> text.trim().ifEmpty { "0" }.toIntOrNull()?.let { count = it } },
                    onTick = { count = target },
                    onUntick = { untickAsked = true },
                    onDone = holder::release,
                )
                }
            }
        }
    }

    @Test fun `typing the target ticks the checkbox`() {
        show(0)
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("21")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOn()
    }

    @Test fun `ticking fills the box with the target`() {
        show(4)
        compose.onNodeWithTag(CHECKBOX_TAG).performClick()
        compose.onNodeWithTag(COUNT_BOX_TAG).assertTextEquals("21")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOn()
    }

    @Test fun `unticking asks first and stays ticked`() {
        show(21)
        compose.onNodeWithTag(CHECKBOX_TAG).performClick()
        assertEquals(true, untickAsked)
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOn()
        compose.onNodeWithTag(COUNT_BOX_TAG).assertTextEquals("21")
    }

    @Test fun `typing below the target unticks`() {
        show(21)
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("3")
        compose.onNodeWithTag(CHECKBOX_TAG).assertIsOff()
    }

    @Test fun `leading zeros are dropped`() {
        show(0)
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("05")
        compose.onNodeWithTag(COUNT_BOX_TAG).assertTextEquals("5")
    }

    @Test fun `the box is compact`() {
        show(0)
        val box = compose.onNodeWithTag(COUNT_BOX_TAG).getUnclippedBoundsInRoot()
        assertTrue("height ${(box.bottom - box.top)}", (box.bottom - box.top) <= 40.dp)
        assertTrue("width ${(box.right - box.left)}", (box.right - box.left) <= 72.dp)
    }

    @Test fun `tapping off the box lets it go`() {
        show(0)
        compose.onNodeWithTag(COUNT_BOX_TAG).performClick().assertIsFocused()
        compose.onNodeWithTag(SCREEN_TAG).performTouchInput { click(bottomCenter - Offset(0f, 20f)) }
        compose.onNodeWithTag(COUNT_BOX_TAG).assertIsNotFocused()
    }

    @Test fun `Done on the keyboard lets the box go`() {
        show(0)
        compose.onNodeWithTag(COUNT_BOX_TAG).performClick().assertIsFocused()
        compose.onNodeWithTag(COUNT_BOX_TAG).performImeAction()
        compose.onNodeWithTag(COUNT_BOX_TAG).assertIsNotFocused()
    }

    @Test fun `letters are ignored`() {
        show(4)
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("4a")
        compose.onNodeWithTag(COUNT_BOX_TAG).assertTextEquals("4")
    }
}
