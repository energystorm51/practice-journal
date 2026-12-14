package dev.practicejournal.core.settings.data

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.practicejournal.core.settings.model.Settings
import dev.practicejournal.core.settings.model.ThemeChoice
import java.time.LocalTime

/** The stored keys. Their names are in the file on the phone, so they never change. */
internal object SettingsKeys {
    val remindersOn = booleanPreferencesKey("remindersOn")
    /** Minutes after midnight, so 08:00 is 480. */
    val firstReminder = intPreferencesKey("firstReminder")
    val intervalHours = intPreferencesKey("reminderIntervalHours")
    val theme = stringPreferencesKey("theme")
    val guideSeen = booleanPreferencesKey("guideSeen")
}

/** Reads the stored values, with the defaults for anything never set. */
internal fun Preferences.toSettings(): Settings {
    val defaults = Settings()
    return Settings(
        remindersOn = this[SettingsKeys.remindersOn] ?: defaults.remindersOn,
        firstReminder = this[SettingsKeys.firstReminder]?.let { LocalTime.of(it / 60, it % 60) }
            ?: defaults.firstReminder,
        intervalHours = this[SettingsKeys.intervalHours] ?: defaults.intervalHours,
        theme = ThemeChoice.fromCode(this[SettingsKeys.theme]),
        guideSeen = this[SettingsKeys.guideSeen] ?: defaults.guideSeen,
    )
}

internal fun LocalTime.toMinuteOfDay(): Int = hour * 60 + minute
