package dev.practicejournal.core.days

import dev.practicejournal.core.days.model.DayStatus
import dev.practicejournal.core.goals.GoalsRepository
import dev.practicejournal.core.goals.data.GoalTargetEntity
import dev.practicejournal.core.goals.model.PracticeType.NIANJING
import dev.practicejournal.core.goals.model.PracticeType.XIAOFANGZI
import dev.practicejournal.core.testing.date
import dev.practicejournal.core.testing.inMemoryDatabase
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Goal A (念经, 21) and goal B (小房子, 3), both from 12-01; today is 12-10. */
@RunWith(RobolectricTestRunner::class)
class DaysRepositoryTest {

    private val db = inMemoryDatabase()
    private val today = MutableStateFlow(date("12-10"))
    private val days = DaysRepository(db, today)

    private var a = 0L
    private var b = 0L

    @Before fun setUpGoals() = runTest {
        a = db.goalDao().insertGoalWithTarget(NIANJING, "大悲咒", date("12-01"), 21)
        b = db.goalDao().insertGoalWithTarget(XIAOFANGZI, "小房子", date("12-01"), 3)
    }

    @After fun close() = db.close()

    private suspend fun countOf(goalId: Long, on: String) =
        days.day(date(on)).first().goals.single { it.goalId == goalId }.count

    private suspend fun completeDay(on: String) {
        days.tick(date(on), a)
        days.tick(date(on), b)
    }

    @Test fun `a day with no counts yet`() = runTest {
        val view = days.day(date("12-10")).first()
        assertEquals(listOf(0 to 21, 0 to 3), view.goals.map { it.count to it.target })
        assertEquals(DayStatus.IN_PROGRESS, view.status)
    }

    @Test fun `setting a count`() = runTest {
        assertTrue(days.setCount(date("12-10"), b, "2"))
        assertEquals(2, countOf(b, "12-10"))
    }

    @Test fun `a cleared box saves zero`() = runTest {
        days.setCount(date("12-10"), b, "2")
        assertTrue(days.setCount(date("12-10"), b, ""))
        assertEquals(0, countOf(b, "12-10"))
    }

    @Test fun `ticking uses that day's target`() = runTest {
        db.goalDao().upsertTarget(GoalTargetEntity(a, date("12-10"), 30))

        days.tick(date("12-09"), a)

        assertEquals(21, countOf(a, "12-09"))
    }

    @Test fun `ticking everything makes a lotus and adds to the streak`() = runTest {
        assertEquals(0, days.streak.first())

        completeDay("12-10")

        assertEquals(DayStatus.LOTUS, days.day(date("12-10")).first().status)
        assertEquals(1, days.streak.first())
    }

    @Test fun `editing a past day updates the month and the streak`() = runTest {
        completeDay("12-09")

        assertEquals(DayStatus.LOTUS, days.day(date("12-09")).first().status)
        assertEquals(1, days.month(YearMonth.of(2026, 12)).first().lotusCount)
        assertEquals(1, days.streak.first())
    }

    @Test fun `no counts for future days`() = runTest {
        assertFalse(days.setCount(date("12-11"), a, "1"))
        days.tick(date("12-11"), a)
        assertTrue(db.countDao().allCounts().first().isEmpty())
    }

    @Test fun `bad text is ignored`() = runTest {
        assertFalse(days.setCount(date("12-10"), a, "-1"))
        assertFalse(days.setCount(date("12-10"), a, "abc"))
        assertTrue(db.countDao().allCounts().first().isEmpty())
    }

    @Test fun `a day lists goals in the order set in 功课`() = runTest {
        val c = db.goalDao().insertGoalWithTarget(NIANJING, "心经", date("12-01"), 7)
        GoalsRepository(db, today).reorder(NIANJING, listOf(c, a))

        assertEquals(listOf(c, a, b), days.day(date("12-05")).first().goals.map { it.goalId })
    }

    @Test fun `saving several counts at once`() = runTest {
        assertTrue(days.setCounts(date("12-10"), mapOf(a to "5", b to "")))
        assertEquals(5, countOf(a, "12-10"))
        assertEquals(0, countOf(b, "12-10"))
        assertEquals(2, db.countDao().allCounts().first().size)
    }

    @Test fun `one bad count saves none of them`() = runTest {
        assertFalse(days.setCounts(date("12-10"), mapOf(a to "5", b to "x")))
        assertFalse(days.setCounts(date("12-11"), mapOf(a to "5")))
        assertTrue(db.countDao().allCounts().first().isEmpty())
    }

    @Test fun `previewing counts ticks and fills the ring without saving`() = runTest {
        val preview = days.day(date("12-10")).first().withCounts(mapOf(a to 21, b to 1))

        assertEquals(listOf(21 to true, 1 to false), preview.goals.map { it.count to it.done })
        assertEquals(1, preview.met)
        assertEquals(0, countOf(a, "12-10"))
    }

    @Test fun `unticking sets the count to 0, even from above the target`() = runTest {
        days.setCount(date("12-10"), a, "30")

        days.untick(date("12-10"), a)

        assertEquals(0, countOf(a, "12-10"))
    }

    @Test fun `unticking a past day leaves the other days and goals alone`() = runTest {
        completeDay("12-08")
        completeDay("12-09")

        days.untick(date("12-08"), a)

        assertEquals(0, countOf(a, "12-08"))
        assertTrue(countOf(b, "12-08") > 0)
        assertEquals(21, countOf(a, "12-09"))
    }

    @Test fun `the month view`() = runTest {
        completeDay("12-02")
        completeDay("12-03")
        days.setCount(date("12-04"), a, "21")

        val month = days.month(YearMonth.of(2026, 12)).first()

        assertEquals(2, month.lotusCount)
        assertEquals(DayStatus.MISSED, month.days[3].status)
        assertEquals(1, month.days[3].met)
        assertEquals(DayStatus.IN_PROGRESS, month.days[9].status)
        assertEquals(DayStatus.FUTURE, month.days[10].status)
    }

    @Test fun `at midnight an unfinished today becomes missed`() = runTest {
        days.tick(date("12-10"), a)
        assertEquals(DayStatus.IN_PROGRESS, days.day(date("12-10")).first().status)

        today.value = date("12-11")

        assertEquals(DayStatus.MISSED, days.day(date("12-10")).first().status)
    }
}
