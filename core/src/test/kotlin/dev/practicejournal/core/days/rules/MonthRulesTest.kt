package dev.practicejournal.core.days.rules

import dev.practicejournal.core.days.model.DayStatus
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.core.goals.rules.GoalFacts
import dev.practicejournal.core.goals.rules.NameChange
import dev.practicejournal.core.goals.rules.TargetChange
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class MonthRulesTest {

    private val today = LocalDate.parse("2026-12-10")
    private val start = LocalDate.parse("2026-11-01")
    private val goal = GoalFacts(1, PracticeType.NIANJING, listOf(NameChange(start, "大悲咒")), start, null, listOf(TargetChange(start, 21)))

    private fun metOn(vararg dates: String) =
        dates.associate { LocalDate.parse(it) to mapOf(1L to 21) }

    private val december = YearMonth.of(2026, 12)

    @Test fun `every date is listed`() {
        val days = month(december, today, listOf(goal), emptyMap()).days
        assertEquals(31, days.size)
        assertEquals(LocalDate.parse("2026-12-01"), days.first().date)
        assertEquals(LocalDate.parse("2026-12-31"), days.last().date)
    }

    @Test fun `lotus days are counted, today included`() {
        val counts = metOn("2026-12-02", "2026-12-03", "2026-12-09", "2026-12-10")
        assertEquals(4, month(december, today, listOf(goal), counts).lotusCount)
    }

    @Test fun `other months don't count`() {
        val counts = metOn("2026-11-30", "2026-12-02")
        assertEquals(1, month(december, today, listOf(goal), counts).lotusCount)
    }

    @Test fun `future days are blank`() {
        val after = month(december, today, listOf(goal), emptyMap()).days.drop(10)
        assertEquals(setOf(DayStatus.FUTURE), after.map { it.status }.toSet())
        assertEquals(0, after.sumOf { it.met })
    }

    @Test fun `a leap February`() =
        assertEquals(29, month(YearMonth.of(2028, 2), today, listOf(goal), emptyMap()).days.size)
}
