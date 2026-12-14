package dev.practicejournal.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.practicejournal.notify.SystemPage
import dev.practicejournal.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReminderGuideTest {

    @get:Rule val compose = createComposeRule()

    private var allowAsked = false
    private val opened = mutableListOf<SystemPage>()
    private var done = false

    private fun show(notificationsAllowed: Boolean) = compose.setContent {
        AppTheme {
            ReminderGuideContent(
                notificationsAllowed = notificationsAllowed,
                onAllowNotifications = { allowAsked = true },
                onOpenPage = { opened += it },
                onDone = { done = true },
            )
        }
    }

    @Test fun `the three steps are listed`() {
        show(notificationsAllowed = false)
        compose.onNodeWithText("开启每日提醒").assertIsDisplayed()
        compose.onNodeWithText("允许通知").assertIsDisplayed()
        compose.onNodeWithText("打开「自启动」").assertIsDisplayed()
        compose.onNodeWithText("省电策略选「无限制」").assertIsDisplayed()
    }

    @Test fun `notifications not yet allowed can be allowed from here`() {
        show(notificationsAllowed = false)
        compose.onNodeWithText("允许").performClick()
        assertTrue(allowAsked)
    }

    @Test fun `allowed notifications show as done`() {
        show(notificationsAllowed = true)
        compose.onNodeWithText("已开启").assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithText("允许").fetchSemanticsNodes().size)
    }

    @Test fun `the HyperOS steps open their pages`() {
        show(notificationsAllowed = true)
        val buttons = compose.onAllNodesWithText("去设置")
        buttons[0].performClick()
        buttons[1].performClick()
        assertEquals(listOf(SystemPage.AUTOSTART, SystemPage.BATTERY), opened)
    }

    @Test fun `done closes the guide`() {
        show(notificationsAllowed = true)
        compose.onNodeWithText("完成").performScrollTo().performClick()
        assertTrue(done)
    }
}
