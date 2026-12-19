package dev.practicejournal.core.goals

import dev.practicejournal.core.days.DaysRepository
import dev.practicejournal.core.days.data.GoalCountEntity
import dev.practicejournal.core.goals.data.GoalNameEntity
import dev.practicejournal.core.goals.data.GoalTargetEntity
import dev.practicejournal.core.goals.model.GoalProblem
import dev.practicejournal.core.goals.model.PracticeType.BAIHUA
import dev.practicejournal.core.goals.model.PracticeType.NIANJING
import dev.practicejournal.core.goals.model.PracticeType.XIAOFANGZI
import dev.practicejournal.core.testing.date
import dev.practicejournal.core.testing.fixedToday
import dev.practicejournal.core.testing.inMemoryDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GoalsRepositoryTest {

    private val db = inMemoryDatabase()
    private val goals = GoalsRepository(db, fixedToday())

    @After fun close() = db.close()

    private suspend fun goalRow(id: Long) = db.goalDao().goals().first().single { it.id == id }
    private suspend fun targetRows(id: Long) = db.goalDao().targets().first().filter { it.goalId == id }
    private suspend fun nameRows(id: Long) = db.goalDao().names().first().filter { it.goalId == id }
    private suspend fun nameOn(day: String) = DaysRepository(db, fixedToday()).day(date(day)).first()
        .groups.single().goals.single().name
    private suspend fun countToday(id: Long, count: Int) = db.countDao().upsert(GoalCountEntity(id, date("12-10"), count))
    private suspend fun goalSince1st() = db.goalDao().insertGoalWithTarget(NIANJING, "大悲咒", date("12-01"), 21)

    @Test fun `adding a goal starts it today with today's target`() = runTest {
        assertEquals(emptySet<GoalProblem>(), goals.add(NIANJING, " 大悲咒 ", "21"))

        val goal = goals.activeGoals.first().single()
        assertEquals("大悲咒", goal.name)
        assertEquals(21, goal.target)
        assertEquals(date("12-10"), goalRow(goal.id).startDate)
        assertEquals(listOf(GoalTargetEntity(goal.id, date("12-10"), 21)), targetRows(goal.id))
        assertEquals(listOf(GoalNameEntity(goal.id, date("12-10"), "大悲咒")), nameRows(goal.id))
    }

    @Test fun `goals are listed by type, then in the order added`() = runTest {
        goals.add(XIAOFANGZI, "小房子", "3")
        goals.add(NIANJING, "大悲咒", "21")
        goals.add(BAIHUA, "白话佛法", "1")
        goals.add(NIANJING, "心经", "7")

        assertEquals(listOf("大悲咒", "心经", "小房子", "白话佛法"), goals.activeGoals.first().map { it.name })
    }

    @Test fun `goals can be reordered within their type`() = runTest {
        goals.add(NIANJING, "大悲咒", "21")
        goals.add(XIAOFANGZI, "小房子", "3")
        goals.add(NIANJING, "心经", "7")
        goals.add(NIANJING, "往生咒", "3")
        val ids = goals.activeGoals.first().associate { it.name to it.id }

        assertTrue(goals.reorder(NIANJING, listOf(ids.getValue("往生咒"), ids.getValue("大悲咒"), ids.getValue("心经"))))

        assertEquals(listOf("往生咒", "大悲咒", "心经", "小房子"), goals.activeGoals.first().map { it.name })
    }

    @Test fun `a new goal goes last in its type`() = runTest {
        goals.add(NIANJING, "大悲咒", "21")
        goals.add(NIANJING, "心经", "7")
        val ids = goals.activeGoals.first().map { it.id }
        goals.reorder(NIANJING, ids.reversed())

        goals.add(NIANJING, "往生咒", "3")

        assertEquals(listOf("心经", "大悲咒", "往生咒"), goals.activeGoals.first().map { it.name })
    }

    @Test fun `a reorder that isn't exactly the type's goals is refused`() = runTest {
        goals.add(NIANJING, "大悲咒", "21")
        goals.add(XIAOFANGZI, "小房子", "3")
        val (a, b) = goals.activeGoals.first().map { it.id }

        assertFalse(goals.reorder(NIANJING, listOf(b, a)))
        assertFalse(goals.reorder(NIANJING, emptyList()))
        assertEquals(listOf("大悲咒", "小房子"), goals.activeGoals.first().map { it.name })
    }

    @Test fun `a bad goal is refused with its problems`() = runTest {
        assertEquals(setOf(GoalProblem.NAME_MISSING, GoalProblem.TARGET_INVALID), goals.add(NIANJING, "  ", "0"))
        assertEquals(emptyList<Any>(), goals.activeGoals.first())
    }

    @Test fun `goal problems`() {
        assertEquals(emptySet<GoalProblem>(), goals.problems("大悲咒", "21"))
        assertEquals(setOf(GoalProblem.NAME_MISSING), goals.problems("   ", "21"))
        assertEquals(emptySet<GoalProblem>(), goals.problems("一二三四五六七八九十一二三四五六七八九十", "21"))
        assertEquals(setOf(GoalProblem.NAME_TOO_LONG), goals.problems("一二三四五六七八九十一二三四五六七八九十一", "21"))
        assertEquals(setOf(GoalProblem.TARGET_INVALID), goals.problems("大悲咒", ""))
        assertEquals(setOf(GoalProblem.TARGET_INVALID), goals.problems("大悲咒", "0"))
        assertEquals(emptySet<GoalProblem>(), goals.problems("大悲咒", "99999"))
        assertEquals(setOf(GoalProblem.TARGET_INVALID), goals.problems("大悲咒", "100000"))
        assertEquals(setOf(GoalProblem.TARGET_INVALID), goals.problems("大悲咒", "2.5"))
    }

    @Test fun `a rename applies from today and past days keep the old name`() = runTest {
        val id = goalSince1st()

        goals.edit(id, "心经", "21")

        assertEquals("心经", goals.activeGoals.first().single().name)
        assertEquals("心经", nameOn("12-10"))
        assertEquals("大悲咒", nameOn("12-09"))
        assertEquals(1, targetRows(id).size)
    }

    @Test fun `a rename after some work today still applies from today`() = runTest {
        val id = goalSince1st()
        countToday(id, 20)

        goals.edit(id, "心经", "21")

        assertEquals("心经", nameOn("12-10"))
    }

    @Test fun `a rename once today's target is met waits for tomorrow`() = runTest {
        val id = goalSince1st()
        countToday(id, 21)

        goals.edit(id, "心经", "21")

        assertEquals("大悲咒", goals.activeGoals.first().single().name)
        assertEquals("大悲咒", nameOn("12-10"))
        assertEquals("心经", nameOn("12-11"))
    }

    @Test fun `a new target applies from today and keeps the old one for past days`() = runTest {
        val id = goalSince1st()

        goals.edit(id, "大悲咒", "30")

        assertEquals(30, goals.activeGoals.first().single().target)
        assertEquals(
            listOf(GoalTargetEntity(id, date("12-01"), 21), GoalTargetEntity(id, date("12-10"), 30)),
            targetRows(id),
        )
    }

    @Test fun `a new target once today's target is met waits for tomorrow`() = runTest {
        val id = goalSince1st()
        countToday(id, 25)

        goals.edit(id, "大悲咒", "30")

        assertEquals(21, goals.activeGoals.first().single().target)
        assertEquals(
            listOf(GoalTargetEntity(id, date("12-01"), 21), GoalTargetEntity(id, date("12-11"), 30)),
            targetRows(id),
        )
    }

    @Test fun `changing a target twice in a day keeps the last`() = runTest {
        val id = goalSince1st()

        goals.edit(id, "大悲咒", "30")
        goals.edit(id, "大悲咒", "25")

        assertEquals(listOf(21, 25), targetRows(id).map { it.target })
    }

    @Test fun `editing only the name keeps a target waiting for tomorrow`() = runTest {
        val id = goalSince1st()
        countToday(id, 21)
        goals.edit(id, "大悲咒", "30")

        goals.edit(id, "心经", "21")

        assertEquals(listOf(21, 30), targetRows(id).map { it.target })
        assertEquals("心经", nameOn("12-11"))
    }

    @Test fun `a change for today replaces one waiting for tomorrow`() = runTest {
        val id = goalSince1st()
        countToday(id, 21)
        goals.edit(id, "心经", "30")
        countToday(id, 5)

        goals.edit(id, "往生咒", "25")

        assertEquals(
            listOf(GoalTargetEntity(id, date("12-01"), 21), GoalTargetEntity(id, date("12-10"), 25)),
            targetRows(id),
        )
        assertEquals(listOf("大悲咒", "往生咒"), nameRows(id).map { it.name })
    }

    @Test fun `deleting with nothing done today removes it from today`() = runTest {
        val id = db.goalDao().insertGoalWithTarget(NIANJING, "大悲咒", date("12-01"), 21)

        goals.delete(id)

        assertEquals(date("12-10"), goalRow(id).deletedDate)
        assertEquals(emptyList<Any>(), goals.activeGoals.first())
    }

    @Test fun `deleting after some work today keeps it on today`() = runTest {
        val id = db.goalDao().insertGoalWithTarget(NIANJING, "大悲咒", date("12-01"), 21)
        countToday(id, 5)

        goals.delete(id)

        assertEquals(date("12-11"), goalRow(id).deletedDate)
        assertEquals(emptyList<Any>(), goals.activeGoals.first())
    }

    @Test fun `deleting keeps past counts`() = runTest {
        val id = db.goalDao().insertGoalWithTarget(NIANJING, "大悲咒", date("12-01"), 21)
        db.countDao().upsert(GoalCountEntity(id, date("12-05"), 21))

        goals.delete(id)

        assertTrue(db.countDao().allCounts().first().any { it.goalId == id && it.count == 21 })
    }
}
