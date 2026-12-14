package dev.practicejournal.core.reminders

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.practicejournal.core.days.DaysRepository
import dev.practicejournal.core.goals.GoalsRepository
import dev.practicejournal.core.goals.model.PracticeType.NIANJING
import dev.practicejournal.core.reminders.model.Progress
import dev.practicejournal.core.settings.SettingsRepository
import dev.practicejournal.core.testing.SettableClock
import dev.practicejournal.core.testing.adelaide
import dev.practicejournal.core.testing.inMemoryDatabase
import dev.practicejournal.core.today
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RemindersRepositoryTest {

    @get:Rule val folder = TemporaryFolder()

    private val db = inMemoryDatabase()
    private val clock = SettableClock("2026-12-14T10:00")
    private val today = today(clock)
    private val goals = GoalsRepository(db, today)
    private val days = DaysRepository(db, today)
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val settings by lazy {
        SettingsRepository(PreferenceDataStoreFactory.create(scope = scope) { File(folder.root, "s.preferences_pb") })
    }
    private val reminders by lazy { RemindersRepository(settings, days, clock) }

    @After fun close() {
        scope.cancel()
        db.close()
    }

    private fun at(text: String): Instant = LocalDateTime.parse(text).atZone(adelaide).toInstant()
    private val monday = LocalDate.parse("2026-12-14")

    private suspend fun addGoals(vararg targets: Int): List<Long> {
        targets.forEachIndexed { i, target -> goals.add(NIANJING, "功课$i", "$target") }
        return goals.activeGoals.first().map { it.id }
    }

    @Test fun `while the day is in progress the next reminder is later today`() = runTest {
        addGoals(21)
        assertEquals(at("2026-12-14T12:00"), reminders.next())
    }

    @Test fun `once the day is a lotus the next reminder is tomorrow morning`() = runTest {
        addGoals(21).forEach { days.tick(monday, it) }
        assertEquals(at("2026-12-15T08:00"), reminders.next())
    }

    @Test fun `a day with nothing due waits for tomorrow`() = runTest {
        assertEquals(at("2026-12-15T08:00"), reminders.next())
    }

    @Test fun `switched off there is no next reminder`() = runTest {
        addGoals(21)
        settings.setRemindersOn(false)
        assertNull(reminders.next())
    }

    @Test fun `the next reminder follows the settings`() = runTest {
        addGoals(21)
        settings.setFirstReminder(LocalTime.of(9, 0))
        settings.setIntervalHours(2)
        assertEquals(at("2026-12-14T11:00"), reminders.next())
    }

    @Test fun `the next reminder uses the clock's date, even past midnight`() = runTest {
        addGoals(21).forEach { days.tick(monday, it) }
        clock.now = at("2026-12-15T07:00")
        // Monday was a lotus, but Tuesday hasn't started: Tuesday 08:00.
        assertEquals(at("2026-12-15T08:00"), reminders.next())
    }

    @Test fun `progress while in progress`() = runTest {
        val ids = addGoals(21, 3, 7)
        days.tick(monday, ids[0])
        assertEquals(Progress(met = 1, total = 3), reminders.progressNow())
    }

    @Test fun `no progress once the day is a lotus`() = runTest {
        addGoals(21, 3).forEach { days.tick(monday, it) }
        assertNull(reminders.progressNow())
    }

    @Test fun `no progress on a day with nothing due`() = runTest {
        assertNull(reminders.progressNow())
    }

    @Test fun `the plan closes when the day completes and opens again on an untick`() = runTest {
        val id = addGoals(21).single()
        assertTrue(reminders.plan.first().todayOpen)

        days.tick(monday, id)
        assertFalse(reminders.plan.first().todayOpen)

        days.setCount(monday, id, "5")
        assertTrue(reminders.plan.first().todayOpen)
    }

    @Test fun `the plan follows the settings`() = runTest {
        settings.setFirstReminder(LocalTime.of(9, 0))
        settings.setRemindersOn(false)
        val plan = reminders.plan.first()
        assertEquals(LocalTime.of(9, 0), plan.firstReminder)
        assertFalse(plan.remindersOn)
        assertEquals(monday, plan.date)
    }

    @Test fun `the day's times for 设置's preview line`() {
        assertEquals(
            listOf(LocalTime.of(8, 0), LocalTime.of(13, 0), LocalTime.of(18, 0), LocalTime.of(23, 0)),
            reminders.timesOfDay(LocalTime.of(8, 0), 5),
        )
    }
}
