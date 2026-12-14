package dev.practicejournal.core.reminders.model

import java.time.LocalDate
import java.time.LocalTime

/**
 * Everything the next reminder depends on. The app re-arms its one alarm whenever this
 * changes: a setting, today's date, or whether today still needs finishing.
 */
data class ReminderPlan(
    val remindersOn: Boolean,
    val firstReminder: LocalTime,
    val intervalHours: Int,
    val date: LocalDate,
    /** Today has goals due and isn't a lotus yet. */
    val todayOpen: Boolean,
)
