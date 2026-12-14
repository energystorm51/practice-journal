package dev.practicejournal.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.practicejournal.core.settings.model.ThemeChoice
import dev.practicejournal.notify.SystemPage
import dev.practicejournal.theme.AppTheme
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsContentTest {

    @get:Rule val compose = createComposeRule()

    private var theme: ThemeChoice? = null
    private var remindersOn: Boolean? = null
    private var pickTime = false
    private var picked: LocalTime? = null
    private var intervalUp = false
    private var opened: SystemPage? = null

    private fun show(state: SettingsUiState = SettingsUiState(loading = false)) = compose.setContent {
        AppTheme {
            SettingsContent(
                state = state,
                actions = SettingsActions(
                    onTheme = { theme = it },
                    onRemindersOn = { remindersOn = it },
                    onPickTime = { pickTime = true },
                    onTimePicked = { picked = it },
                    onIntervalUp = { intervalUp = true },
                    onOpenPage = { opened = it },
                ),
            )
        }
    }

    @Test fun `the phone's setting is chosen at first`() {
        show()
        compose.onNodeWithText("跟随系统").assertIsSelected()
    }

    @Test fun `choosing dark saves it`() {
        show()
        compose.onNodeWithText("深色").performClick()
        assertEquals(ThemeChoice.DARK, theme)
    }

    @Test fun `the saved choice is shown`() {
        show(SettingsUiState(loading = false, theme = ThemeChoice.LIGHT))
        compose.onNodeWithText("浅色").assertIsSelected()
    }

    private val defaults = SettingsUiState(
        loading = false,
        todaysTimes = listOf("08:00", "12:00", "16:00", "20:00").map(LocalTime::parse),
    )

    @Test fun `the day's times are listed under the interval`() {
        show(defaults)
        compose.onNodeWithText("今天：08:00 · 12:00 · 16:00 · 20:00").assertIsDisplayed()
        compose.onNodeWithText("08:00").assertIsDisplayed()
        compose.onNodeWithText("4 小时").assertIsDisplayed()
    }

    @Test fun `the switch turns reminders off`() {
        show(defaults)
        compose.onNodeWithTag(REMINDERS_SWITCH_TAG).performClick()
        assertEquals(false, remindersOn)
    }

    @Test fun `with reminders off the time and interval can't be changed`() {
        show(defaults.copy(remindersOn = false))
        compose.onNodeWithTag(REMINDERS_SWITCH_TAG).assertIsOff()
        compose.onNodeWithContentDescription("增加间隔").assertIsNotEnabled()
        compose.onNodeWithText("08:00").performClick()
        assertEquals(false, pickTime)
    }

    @Test fun `tapping the time opens the picker`() {
        show(defaults)
        compose.onNodeWithText("08:00").performClick()
        assertTrue(pickTime)
    }

    @Test fun `the picker saves the time`() {
        show(defaults.copy(pickingTime = true))
        compose.onNodeWithText("确定").performClick()
        assertEquals(LocalTime.of(8, 0), picked)
    }

    @Test fun `plus adds an hour`() {
        show(defaults)
        compose.onNodeWithContentDescription("增加间隔").performClick()
        assertTrue(intervalUp)
    }

    @Test fun `minus stops at one hour`() {
        show(defaults.copy(intervalHours = 1))
        compose.onNodeWithContentDescription("减少间隔").assertIsNotEnabled()
        compose.onNodeWithContentDescription("增加间隔").assertIsEnabled()
    }

    @Test fun `plus stops at twelve hours`() {
        show(defaults.copy(intervalHours = 12))
        compose.onNodeWithContentDescription("增加间隔").assertIsNotEnabled()
        compose.onNodeWithContentDescription("减少间隔").assertIsEnabled()
    }

    @Test fun `the banner shows when notifications are blocked and opens their settings`() {
        show(defaults.copy(notificationsBlocked = true))
        compose.onNodeWithText("通知已关闭，收不到提醒").assertIsDisplayed()
        compose.onNodeWithText("去开启").performClick()
        assertEquals(SystemPage.NOTIFICATIONS, opened)
    }

    @Test fun `no banner while notifications are allowed`() {
        show(defaults)
        compose.onNodeWithText("通知已关闭，收不到提醒").assertDoesNotExist()
    }

    @Test fun `the HyperOS shortcuts open their pages`() {
        show(defaults)
        compose.onNodeWithText("自启动").performScrollTo().performClick()
        assertEquals(SystemPage.AUTOSTART, opened)
        compose.onNodeWithText("省电策略：无限制").performScrollTo().performClick()
        assertEquals(SystemPage.BATTERY, opened)
        compose.onNodeWithText("通知设置").performScrollTo().performClick()
        assertEquals(SystemPage.NOTIFICATIONS, opened)
    }
}
