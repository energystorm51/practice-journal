package dev.practicejournal.core.settings.rules

import dev.practicejournal.core.settings.model.SettingsLimits

/** Whole hours from 1 to 12 between reminders. */
internal fun intervalAllowed(hours: Int): Boolean =
    hours in SettingsLimits.MIN_INTERVAL_HOURS..SettingsLimits.MAX_INTERVAL_HOURS
