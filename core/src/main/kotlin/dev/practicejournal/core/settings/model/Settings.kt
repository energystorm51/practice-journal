package dev.practicejournal.core.settings.model

import java.time.LocalTime

/** Everything 设置 stores (spec §6.2). The defaults are what a fresh install starts with. */
data class Settings(
    /** 每日提醒: whether reminders ring at all. */
    val remindersOn: Boolean = true,
    /** The day's first reminder (spec §3.6). */
    val firstReminder: LocalTime = LocalTime.of(8, 0),
    /** Hours between reminders, within [SettingsLimits]. */
    val intervalHours: Int = 4,
    /** 外观: light, dark, or the phone's own setting. */
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    /** Whether the first-run reminder guide has been shown. */
    val guideSeen: Boolean = false,
)
