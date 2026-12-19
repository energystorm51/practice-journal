package dev.practicejournal.core.days.rules

import dev.practicejournal.core.days.model.DayStatus
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.core.goals.model.PracticeType.BAIHUA
import dev.practicejournal.core.goals.model.PracticeType.NIANJING
import dev.practicejournal.core.goals.model.PracticeType.XIAOFANGZI
import dev.practicejournal.core.goals.rules.GoalFacts
import dev.practicejournal.core.goals.rules.NameChange
import dev.practicejournal.core.goals.rules.TargetChange
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DayRulesTest {

    private fun d(text: String) = LocalDate.parse("2026-$text")
    private val today = d("12-10")

    private fun goal(
        id: Long,
        type: PracticeType,
        target: Int,
        start: String = "12-01",
        deleted: String? = null,
        changes: List<TargetChange> = emptyList(),
    ) = GoalFacts(
        id = id,
        type = type,
        names = listOf(NameChange(d(start), "goal $id")),
        startDate = d(start),
        deletedDate = deleted?.let(::d),
        history = listOf(TargetChange(d(start), target)) + changes,
    )

    private val a = goal(1, NIANJING, 21)
    private val b = goal(2, XIAOFANGZI, 3)

    private fun day(date: String, goals: List<GoalFacts>, counts: Map<Long, Int>) =
        buildDay(d(date), today, goals, counts)

    @Test fun `each day shows the name the goal had that day`() {
        val renamed = a.copy(names = a.names + NameChange(d("12-08"), "心经"))
        assertEquals("goal 1", day("12-07", listOf(renamed), emptyMap()).groups.single().goals.single().name)
        assertEquals("心经", day("12-08", listOf(renamed), emptyMap()).groups.single().goals.single().name)
    }

    @Test fun `nothing due`() =
        assertEquals(DayStatus.NONE, day("11-25", listOf(a, b), emptyMap()).status)

    @Test fun `a future day`() =
        assertEquals(DayStatus.FUTURE, day("12-11", listOf(a, b), emptyMap()).status)

    @Test fun `a past day with everything met`() =
        assertEquals(DayStatus.LOTUS, day("12-09", listOf(a, b), mapOf(1L to 21, 2L to 3)).status)

    @Test fun `today with everything met`() =
        assertEquals(DayStatus.LOTUS, day("12-10", listOf(a, b), mapOf(1L to 21, 2L to 3)).status)

    @Test fun `today not yet met`() =
        assertEquals(DayStatus.IN_PROGRESS, day("12-10", listOf(a, b), mapOf(1L to 21, 2L to 1)).status)

    @Test fun `a past day not met`() =
        assertEquals(DayStatus.MISSED, day("12-09", listOf(a, b), mapOf(1L to 21, 2L to 1)).status)

    @Test fun `a missing count row counts as zero`() {
        val view = day("12-09", listOf(a, b), mapOf(1L to 21))
        assertEquals(0, view.goals.single { it.goalId == 2L }.count)
        assertEquals(DayStatus.MISSED, view.status)
    }

    @Test fun `a count above the target still counts`() =
        assertEquals(DayStatus.LOTUS, day("12-09", listOf(a, b), mapOf(1L to 30, 2L to 3)).status)

    @Test fun `a goal added today takes today's lotus away`() {
        val c = goal(3, BAIHUA, 5, start = "12-10")
        assertEquals(
            DayStatus.IN_PROGRESS,
            day("12-10", listOf(a, b, c), mapOf(1L to 21, 2L to 3)).status,
        )
    }

    @Test fun `a goal added today isn't on past days`() {
        val c = goal(3, BAIHUA, 5, start = "12-10")
        assertEquals(listOf(1L, 2L), day("12-09", listOf(a, b, c), emptyMap()).goals.map { it.goalId })
    }

    @Test fun `a past day keeps the target it had`() {
        val raised = goal(1, NIANJING, 21, changes = listOf(TargetChange(d("12-10"), 30)))
        val row = day("12-09", listOf(raised), mapOf(1L to 21)).goals.single()
        assertEquals(21, row.target)
        assertEquals(true, row.done)
    }

    @Test fun `a deleted goal stays on the days before its deletion`() {
        val deleted = goal(2, XIAOFANGZI, 3, deleted = "12-10")
        assertEquals(listOf(1L, 2L), day("12-09", listOf(a, deleted), emptyMap()).goals.map { it.goalId })
        assertEquals(listOf(1L), day("12-10", listOf(a, deleted), emptyMap()).goals.map { it.goalId })
    }

    @Test fun `goals are grouped by type, then in the order added`() {
        val goals = listOf(goal(1, XIAOFANGZI, 3), goal(2, NIANJING, 21), goal(3, NIANJING, 7))
        val groups = day("12-10", goals, emptyMap()).groups
        assertEquals(listOf(NIANJING, XIAOFANGZI), groups.map { it.type })
        assertEquals(listOf(2L, 3L), groups.first().goals.map { it.goalId })
    }

    @Test fun `met and total`() {
        val view = day("12-10", listOf(a, b), mapOf(1L to 21, 2L to 1))
        assertEquals(1, view.met)
        assertEquals(2, view.total)
    }
}
