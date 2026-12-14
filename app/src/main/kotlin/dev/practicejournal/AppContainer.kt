package dev.practicejournal

import android.content.Context
import dev.practicejournal.core.database.PracticeDatabase
import dev.practicejournal.core.days.DaysRepository
import dev.practicejournal.core.goals.GoalsRepository
import dev.practicejournal.core.reminders.RemindersRepository
import dev.practicejournal.core.settings.SettingsRepository
import dev.practicejournal.core.today
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * Creates the database and the repositories, nothing else. Hand-written instead of a
 * dependency-injection library (spec §5); ViewModel factories and receivers read from it.
 */
class AppContainer(context: Context) {
    private val database = PracticeDatabase.open(context)
    private val clock: Clock = PhoneClock
    private val timeChanges = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val today = today(clock, timeChanges)

    val goals = GoalsRepository(database, today)
    val days = DaysRepository(database, today)
    val settings = SettingsRepository.open(context)
    val reminders = RemindersRepository(settings, days, clock)

    /** The phone's time or timezone was changed: "today" reads the date again. */
    fun timeChanged() {
        timeChanges.tryEmit(Unit)
    }
}

/**
 * The phone's clock in the phone's current timezone. `Clock.systemDefaultZone()` keeps the
 * zone it started with, so after flying somewhere new it would still give the old date.
 */
private object PhoneClock : Clock() {
    override fun getZone(): ZoneId = ZoneId.systemDefault()
    override fun withZone(zone: ZoneId): Clock = system(zone)
    override fun instant(): Instant = Instant.now()
}
