package dev.practicejournal.notify

import android.content.Context
import dev.practicejournal.core.reminders.RemindersRepository

/**
 * While the app's process runs, re-arms the alarm whenever the next reminder might have
 * moved: a count finishes (or reopens) the day, a reminder setting changes, or midnight
 * passes. Once today no longer needs finishing, the reminder showing is cleared.
 */
suspend fun watchReminders(context: Context, reminders: RemindersRepository, alarms: ReminderAlarms) {
    reminders.plan.collect { plan ->
        alarms.arm()
        if (!plan.remindersOn || !plan.todayOpen) ReminderNotification.clear(context)
    }
}
