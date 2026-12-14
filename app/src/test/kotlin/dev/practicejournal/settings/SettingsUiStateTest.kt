package dev.practicejournal.settings

import dev.practicejournal.core.settings.model.Settings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsUiStateTest {

    private fun state(remindersOn: Boolean, allowed: Boolean) =
        settingsUiState(Settings(remindersOn = remindersOn), emptyList(), picking = false, notificationsAllowed = allowed)

    @Test fun `blocked notifications show the banner while reminders are on`() {
        assertTrue(state(remindersOn = true, allowed = false).notificationsBlocked)
    }

    @Test fun `no banner with reminders switched off`() {
        assertFalse(state(remindersOn = false, allowed = false).notificationsBlocked)
    }

    @Test fun `no banner while notifications are allowed`() {
        assertFalse(state(remindersOn = true, allowed = true).notificationsBlocked)
    }
}
