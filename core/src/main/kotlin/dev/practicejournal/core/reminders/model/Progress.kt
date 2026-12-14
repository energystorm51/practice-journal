package dev.practicejournal.core.reminders.model

/** Goals met out of goals due today, for the reminder's 已完成 x/y. */
data class Progress(val met: Int, val total: Int)
