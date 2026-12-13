package dev.practicejournal.core.days.rules

import dev.practicejournal.core.days.model.DayStatus
import dev.practicejournal.core.days.model.DayStatus.IN_PROGRESS
import dev.practicejournal.core.days.model.DayStatus.LOTUS
import dev.practicejournal.core.days.model.DayStatus.MISSED
import dev.practicejournal.core.days.model.DayStatus.NONE
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakRulesTest {

    private val today = LocalDate.parse("2026-12-10")

    /** Statuses for the days ending today, oldest first. Earlier days have nothing due. */
    private fun streakOf(vararg endingToday: DayStatus): Int {
        val start = today.minusDays(endingToday.size - 1L)
        val byDate = endingToday.withIndex().associate { (i, s) -> start.plusDays(i.toLong()) to s }
        return streak(today) { byDate[it] ?: NONE }
    }

    @Test fun `today not done yet doesn't break it`() =
        assertEquals(3, streakOf(LOTUS, LOTUS, LOTUS, IN_PROGRESS))

    @Test fun `today done adds one`() = assertEquals(4, streakOf(LOTUS, LOTUS, LOTUS, LOTUS))

    @Test fun `a missed yesterday leaves only today`() = assertEquals(1, streakOf(LOTUS, LOTUS, MISSED, LOTUS))

    @Test fun `a missed yesterday and today not done`() =
        assertEquals(0, streakOf(LOTUS, LOTUS, MISSED, IN_PROGRESS))

    @Test fun `it stops at the first goal`() = assertEquals(2, streakOf(NONE, LOTUS, LOTUS, IN_PROGRESS))

    @Test fun `editing a past day into a lotus joins two streaks`() {
        assertEquals(2, streakOf(LOTUS, LOTUS, MISSED, LOTUS, LOTUS, IN_PROGRESS))
        assertEquals(5, streakOf(LOTUS, LOTUS, LOTUS, LOTUS, LOTUS, IN_PROGRESS))
    }

    @Test fun `a day with nothing due breaks it`() = assertEquals(1, streakOf(LOTUS, NONE, LOTUS, IN_PROGRESS))
}
