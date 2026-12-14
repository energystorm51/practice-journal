package dev.practicejournal.day

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import dev.practicejournal.theme.AppTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProgressRingTest {

    @get:Rule val compose = createComposeRule()

    private fun show(met: Int, total: Int) = compose.setContent {
        AppTheme { ProgressRing(met = met, total = total) }
    }

    @Test fun `in progress shows met over total`() {
        show(1, 2)
        compose.onNodeWithText("1 / 2").assertIsDisplayed()
        compose.onNodeWithContentDescription("圆满").assertDoesNotExist()
    }

    @Test fun `complete turns into the lotus`() {
        show(2, 2)
        compose.onNodeWithContentDescription("圆满").assertIsDisplayed()
        compose.onNodeWithText("2 / 2").assertDoesNotExist()
    }

    @Test fun `nothing due shows no ring`() {
        show(0, 0)
        compose.onNodeWithText("这天没有功课").assertIsDisplayed()
        compose.onNodeWithText("0 / 0").assertDoesNotExist()
    }

    @Test fun `a finish sparkles, then settles on the lotus`() {
        compose.mainClock.autoAdvance = false
        compose.setContent { AppTheme { ProgressRing(met = 2, total = 2, celebration = 1) } }

        compose.mainClock.advanceTimeBy(100)
        assertTrue(sparkling())
        compose.mainClock.advanceTimeBy(2_000)
        assertFalse(sparkling())
        compose.onNodeWithContentDescription("圆满").assertIsDisplayed()
        compose.onNodeWithText("2 / 2").assertDoesNotExist()
    }

    @Test fun `opening a finished day doesn't sparkle`() {
        compose.mainClock.autoAdvance = false
        show(2, 2)
        compose.mainClock.advanceTimeBy(100)
        assertFalse(sparkling())
    }

    private fun sparkling() =
        compose.onAllNodesWithTag(SPARKLE_TAG).fetchSemanticsNodes().isNotEmpty()
}
