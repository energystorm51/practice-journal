package dev.practicejournal.core.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStoreFile
import dev.practicejournal.core.settings.data.SettingsKeys
import dev.practicejournal.core.settings.data.toMinuteOfDay
import dev.practicejournal.core.settings.data.toSettings
import dev.practicejournal.core.settings.model.Settings
import dev.practicejournal.core.settings.model.ThemeChoice
import dev.practicejournal.core.settings.rules.intervalAllowed
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** 设置's stored values (spec §6.2), in a DataStore file beside the database. */
class SettingsRepository internal constructor(private val store: DataStore<Preferences>) {

    val settings: Flow<Settings> = store.data.map { it.toSettings() }.distinctUntilChanged()

    suspend fun setRemindersOn(on: Boolean) {
        store.edit { it[SettingsKeys.remindersOn] = on }
    }

    suspend fun setFirstReminder(time: LocalTime) {
        store.edit { it[SettingsKeys.firstReminder] = time.toMinuteOfDay() }
    }

    /** Refuses (returns false, saves nothing) anything outside 1–12 hours. */
    suspend fun setIntervalHours(hours: Int): Boolean {
        if (!intervalAllowed(hours)) return false
        store.edit { it[SettingsKeys.intervalHours] = hours }
        return true
    }

    suspend fun setTheme(choice: ThemeChoice) {
        store.edit { it[SettingsKeys.theme] = choice.code }
    }

    suspend fun markGuideSeen() {
        store.edit { it[SettingsKeys.guideSeen] = true }
    }

    companion object {
        /** Opens the settings file. Call once per process, from AppContainer: DataStore allows one per file. */
        fun open(context: Context): SettingsRepository =
            SettingsRepository(
                PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("settings") },
            )
    }
}
