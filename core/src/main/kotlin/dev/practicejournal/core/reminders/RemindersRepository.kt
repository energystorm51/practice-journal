package dev.practicejournal.core.reminders

import dev.practicejournal.core.days.DaysRepository
import dev.practicejournal.core.days.model.DayStatus
import dev.practicejournal.core.days.model.DayView
import dev.practicejournal.core.reminders.model.Progress
import dev.practicejournal.core.reminders.model.ReminderPlan
import dev.practicejournal.core.reminders.rules.nextReminder
import dev.practicejournal.core.reminders.rules.reminderTimes
import dev.practicejournal.core.settings.SettingsRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest

/**
 * When the next reminder rings and what it says (spec §3.6). The times come from
 * `reminders/rules`; this joins them to the settings and today's progress.
 */
class RemindersRepository(
    private val settings: SettingsRepository,
    private val days: DaysRepository,
    private val clock: Clock,
) {
    /** Changes whenever the next reminder might: the app re-arms its alarm on each value. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val plan: Flow<ReminderPlan> =
        combine(settings.settings, days.today.flatMapLatest { days.day(it) }) { s, day ->
            ReminderPlan(s.remindersOn, s.firstReminder, s.intervalHours, day.date, day.isOpen())
        }.distinctUntilChanged()

    /**
     * The moment the one alarm should be set for, or null when reminders are off.
     * Reads the clock directly rather than [plan], so it's right even if the app has been
     * asleep past midnight.
     */
    suspend fun next(): Instant? {
        val s = settings.settings.first()
        if (!s.remindersOn) return null
        val now = ZonedDateTime.now(clock)
        val todayOpen = days.day(now.toLocalDate()).first().isOpen()
        return nextReminder(now, s.firstReminder, s.intervalHours, todayOpen).toInstant()
    }

    /** Today's x/y while today is in progress; null (no notification) otherwise. */
    suspend fun progressNow(): Progress? {
        val day = days.day(LocalDate.now(clock)).first()
        return if (day.isOpen()) Progress(day.met, day.total) else null
    }

    /** The times a day's reminders ring with these settings, for 设置's preview line. */
    fun timesOfDay(first: LocalTime, intervalHours: Int): List<LocalTime> = reminderTimes(first, intervalHours)

    private fun DayView.isOpen() = status == DayStatus.IN_PROGRESS
}
