package dev.practicejournal.core.reminders.rules

import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * The day's reminder times: the first time, then every [intervalHours] until before
 * midnight (spec §3.6). Wall-clock times, so 08:00 stays 08:00 when the clocks change.
 */
internal fun reminderTimes(first: LocalTime, intervalHours: Int): List<LocalTime> {
    val times = mutableListOf<LocalTime>()
    var minutes = first.toSecondOfDay() / 60
    while (minutes < MINUTES_PER_DAY) {
        times += LocalTime.of(minutes / 60, minutes % 60)
        minutes += intervalHours * 60
    }
    return times
}

/**
 * When the one alarm should ring next. While today is open (it has goals and isn't a
 * lotus) that's the first of today's times strictly after [now]; otherwise, or once
 * they've all passed, tomorrow's first time.
 *
 * A time the clocks skip rings just after the jump, and a time they repeat rings once,
 * at its first occurrence, because `atZone` resolves both that way.
 */
internal fun nextReminder(
    now: ZonedDateTime,
    first: LocalTime,
    intervalHours: Int,
    todayOpen: Boolean,
): ZonedDateTime {
    val today = now.toLocalDate()
    if (todayOpen) {
        reminderTimes(first, intervalHours)
            .map { today.atTime(it).atZone(now.zone) }
            .firstOrNull { it.isAfter(now) }
            ?.let { return it }
    }
    return today.plusDays(1).atTime(first).atZone(now.zone)
}

private const val MINUTES_PER_DAY = 24 * 60
