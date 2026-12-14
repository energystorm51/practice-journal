package dev.practicejournal.settings

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.practicejournal.core.settings.model.ThemeChoice
import dev.practicejournal.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsContentTest {

    @get:Rule val compose = createComposeRule()

    private var theme: ThemeChoice? = null

    private fun show(state: SettingsUiState = SettingsUiState(loading = false)) = compose.setContent {
        AppTheme {
            SettingsContent(
                state = state,
                actions = SettingsActions(onTheme = { theme = it }),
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
}
