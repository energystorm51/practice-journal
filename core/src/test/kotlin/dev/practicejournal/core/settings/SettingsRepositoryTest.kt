package dev.practicejournal.core.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.practicejournal.core.settings.model.Settings
import dev.practicejournal.core.settings.model.ThemeChoice
import java.io.File
import java.time.LocalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {

    @get:Rule val folder = TemporaryFolder()

    private val scopes = mutableListOf<CoroutineScope>()

    private fun open(file: File = File(folder.root, "settings.preferences_pb")): SettingsRepository {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob()).also { scopes += it }
        return SettingsRepository(PreferenceDataStoreFactory.create(scope = scope) { file })
    }

    @After fun close() = scopes.forEach { it.cancel() }

    @Test fun `a new file gives the defaults`() = runTest {
        val expected = Settings(
            remindersOn = true,
            firstReminder = LocalTime.of(8, 0),
            intervalHours = 4,
            theme = ThemeChoice.SYSTEM,
            guideSeen = false,
        )
        assertEquals(expected, open().settings.first())
    }

    @Test fun `each setting is saved`() = runTest {
        val repo = open()
        repo.setRemindersOn(false)
        repo.setFirstReminder(LocalTime.of(7, 30))
        assertTrue(repo.setIntervalHours(3))
        repo.setTheme(ThemeChoice.DARK)
        repo.markGuideSeen()

        val settings = repo.settings.first()
        assertFalse(settings.remindersOn)
        assertEquals(LocalTime.of(7, 30), settings.firstReminder)
        assertEquals(3, settings.intervalHours)
        assertEquals(ThemeChoice.DARK, settings.theme)
        assertTrue(settings.guideSeen)
    }

    @Test fun `settings are kept when the file is opened again`() = runTest {
        val file = File(folder.root, "kept.preferences_pb")
        open(file).setFirstReminder(LocalTime.of(7, 30))
        scopes.removeAt(scopes.lastIndex).cancel()

        assertEquals(LocalTime.of(7, 30), open(file).settings.first().firstReminder)
    }

    @Test fun `an interval below one hour is refused`() = runTest {
        val repo = open()
        assertFalse(repo.setIntervalHours(0))
        assertEquals(4, repo.settings.first().intervalHours)
    }

    @Test fun `an interval above twelve hours is refused`() = runTest {
        val repo = open()
        assertFalse(repo.setIntervalHours(13))
        assertEquals(4, repo.settings.first().intervalHours)
    }

    @Test fun `one and twelve hours are both allowed`() = runTest {
        val repo = open()
        assertTrue(repo.setIntervalHours(1))
        assertEquals(1, repo.settings.first().intervalHours)
        assertTrue(repo.setIntervalHours(12))
        assertEquals(12, repo.settings.first().intervalHours)
    }

    @Test fun `a stored theme code nobody knows falls back to the phone's setting`() = runTest {
        assertEquals(ThemeChoice.SYSTEM, ThemeChoice.fromCode("sepia"))
    }
}
