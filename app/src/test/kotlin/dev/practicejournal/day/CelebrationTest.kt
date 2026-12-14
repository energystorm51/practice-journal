package dev.practicejournal.day

import dev.practicejournal.core.days.model.DayStatus
import dev.practicejournal.core.days.model.DayStatus.IN_PROGRESS
import dev.practicejournal.core.days.model.DayStatus.LOTUS
import dev.practicejournal.core.days.model.DayStatus.MISSED
import dev.practicejournal.core.days.model.DayStatus.NONE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CelebrationTest {

    @Test fun `finishing today celebrates`() {
        assertTrue(justFinishedToday(before = IN_PROGRESS, after = LOTUS))
    }

    @Test fun `opening a day that's already a lotus doesn't`() {
        assertFalse(justFinishedToday(before = null, after = LOTUS))
    }

    @Test fun `completing a past day doesn't`() {
        assertFalse(justFinishedToday(before = MISSED, after = LOTUS))
    }

    @Test fun `staying a lotus doesn't celebrate again`() {
        assertFalse(justFinishedToday(before = LOTUS, after = LOTUS))
    }

    @Test fun `a new goal's first count, from nothing due, doesn't`() {
        assertFalse(justFinishedToday(before = NONE, after = LOTUS))
    }

    @Test fun `the count goes up once per finish`() {
        val statuses = listOf(IN_PROGRESS, LOTUS, LOTUS, IN_PROGRESS, LOTUS)
        assertEquals(2, statuses.celebrations().last())
    }

    @Test fun `no count before anything is finished`() {
        assertEquals(listOf(0, 0), listOf(LOTUS, IN_PROGRESS).celebrations())
    }

    private fun List<DayStatus>.celebrations(): List<Int> {
        var before: DayStatus? = null
        var count = 0
        return map { after ->
            count = nextCelebration(count, before, after)
            before = after
            count
        }
    }
}
