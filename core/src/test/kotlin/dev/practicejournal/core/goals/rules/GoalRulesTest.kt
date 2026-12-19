package dev.practicejournal.core.goals.rules

import dev.practicejournal.core.goals.model.PracticeType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalRulesTest {

    private fun d(text: String) = LocalDate.parse("2026-$text")

    private val oneTarget = listOf(TargetChange(d("12-01"), 21))
    private val changedOn8th = oneTarget + TargetChange(d("12-08"), 30)

    @Test fun `one target applies after it starts`() = assertEquals(21, targetOn(oneTarget, d("12-05")))

    @Test fun `the day before a change keeps the old target`() = assertEquals(21, targetOn(changedOn8th, d("12-07")))

    @Test fun `a change applies on its own day`() = assertEquals(30, targetOn(changedOn8th, d("12-08")))

    @Test fun `a change applies after its day`() = assertEquals(30, targetOn(changedOn8th, d("12-09")))

    @Test fun `no target before the first one`() = assertNull(targetOn(oneTarget, d("11-30")))

    @Test fun `history order doesn't matter`() = assertEquals(30, targetOn(changedOn8th.reversed(), d("12-09")))

    @Test fun `not due before its start`() = assertFalse(isDue(d("12-08"), null, d("12-07")))

    @Test fun `due on its start day`() = assertTrue(isDue(d("12-08"), null, d("12-08")))

    @Test fun `due the day before deletion`() = assertTrue(isDue(d("12-01"), d("12-10"), d("12-09")))

    @Test fun `not due from its deletion day`() = assertFalse(isDue(d("12-01"), d("12-10"), d("12-10")))

    @Test fun `deleting with nothing done today removes it from today`() =
        assertEquals(d("12-10"), deletionDate(today = d("12-10"), todaysCount = 0))

    @Test fun `deleting after partial work today keeps it on today`() =
        assertEquals(d("12-11"), deletionDate(today = d("12-10"), todaysCount = 3))

    @Test fun `deleting after completing today keeps it on today`() =
        assertEquals(d("12-11"), deletionDate(today = d("12-10"), todaysCount = 21))

    private val names = listOf(NameChange(d("12-01"), "大悲咒"), NameChange(d("12-08"), "心经"))

    @Test fun `the day before a rename keeps the old name`() = assertEquals("大悲咒", nameOn(names, d("12-07")))

    @Test fun `a rename applies from its own day`() = assertEquals("心经", nameOn(names.reversed(), d("12-08")))

    @Test fun `no name before the first one`() = assertNull(nameOn(names, d("11-30")))

    @Test fun `an edit applies from today while today's target isn't met`() =
        assertEquals(d("12-10"), editTakesEffect(today = d("12-10"), todaysCount = 20, todaysTarget = 21))

    @Test fun `an edit applies from today when nothing is done`() =
        assertEquals(d("12-10"), editTakesEffect(today = d("12-10"), todaysCount = 0, todaysTarget = 21))

    @Test fun `an edit waits for tomorrow once today's target is met`() =
        assertEquals(d("12-11"), editTakesEffect(today = d("12-10"), todaysCount = 21, todaysTarget = 21))

    @Test fun `an edit waits for tomorrow when today went past the target`() =
        assertEquals(d("12-11"), editTakesEffect(today = d("12-10"), todaysCount = 30, todaysTarget = 21))

    @Test fun `practice type codes are fixed`() =
        assertEquals(listOf("nianjing", "xiaofangzi", "baihua"), PracticeType.entries.map { it.code })

    @Test fun `practice type comes back from its code`() =
        PracticeType.entries.forEach { assertEquals(it, PracticeType.fromCode(it.code)) }

    @Test fun `reordering hands out the same places in the new order`() =
        assertEquals(mapOf(3L to 2, 1L to 5, 2L to 9), reorderedPlaces(mapOf(1L to 2, 2L to 5, 3L to 9), listOf(3L, 1L, 2L)))

    @Test fun `reordering needs exactly the same goals`() {
        val places = mapOf(1L to 1, 2L to 2)
        assertNull(reorderedPlaces(places, listOf(2L)))
        assertNull(reorderedPlaces(places, listOf(2L, 1L, 3L)))
        assertNull(reorderedPlaces(places, listOf(2L, 2L)))
    }
}
