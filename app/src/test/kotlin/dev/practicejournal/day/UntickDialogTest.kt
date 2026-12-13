package dev.practicejournal.day

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import dev.practicejournal.theme.AppTheme
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UntickDialogTest {

    @get:Rule val compose = createComposeRule()

    private var confirmed: String? = null
    private var cancelled = false

    private fun show(error: Boolean = false) = compose.setContent {
        AppTheme {
            UntickDialog(
                name = "大悲咒",
                target = 21,
                unit = "遍",
                error = error,
                onConfirm = { confirmed = it },
                onCancel = { cancelled = true },
            )
        }
    }

    @Test fun `confirm sends the real count`() {
        show()
        compose.onNodeWithTag(UNTICK_FIELD_TAG).performTextInput("5")
        compose.onNodeWithText("保存").performClick()
        assertEquals("5", confirmed)
    }

    @Test fun `cancel changes nothing`() {
        show()
        compose.onNodeWithText("取消").performClick()
        assertEquals(true, cancelled)
        assertEquals(null, confirmed)
    }

    @Test fun `a count too high shows why`() {
        show(error = true)
        compose.onNodeWithText("须少于 21").assertIsDisplayed()
    }

    @Test fun `the box is compact with the target beside it`() {
        show()
        val box = compose.onNodeWithTag(UNTICK_FIELD_TAG).getUnclippedBoundsInRoot()
        assertTrue("height ${box.bottom - box.top}", box.bottom - box.top <= 40.dp)
        assertTrue("width ${box.right - box.left}", box.right - box.left <= 72.dp)
        compose.onNodeWithText("/ 21 遍").assertIsDisplayed()
    }

    @Test fun `the box is ready to type in`() {
        show()
        compose.onNodeWithTag(UNTICK_FIELD_TAG).assertIsFocused()
    }

    @Test fun `Done on the keyboard saves`() {
        show()
        compose.onNodeWithTag(UNTICK_FIELD_TAG).performTextInput("3")
        compose.onNodeWithTag(UNTICK_FIELD_TAG).performImeAction()
        assertEquals("3", confirmed)
    }
}
