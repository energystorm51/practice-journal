package dev.practicejournal.day

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Quick edit's one open box (spec §3.2). Goal 1 has 7 saved. */
class QuickEditTest {

    private val start = QuickEdit.start(goalId = 1L, saved = 7)

    @Test fun `the box starts with the saved count and no change`() {
        assertEquals("7", start.draft)
        assertEquals(7, start.count)
        assertFalse(start.hasChanges)
        assertFalse(start.asking)
    }

    @Test fun `typing a new count is a change`() {
        val edit = start.typed("30")
        assertEquals(30, edit.count)
        assertTrue(edit.hasChanges)
    }

    @Test fun `a cleared box counts as 0`() {
        assertEquals(0, start.typed("").count)
        assertTrue(start.typed("").hasChanges)
    }

    @Test fun `typing the saved count back is no change`() {
        assertFalse(start.typed("9").typed("7").hasChanges)
    }

    @Test fun `tapping elsewhere asks only when something changed`() {
        assertTrue(start.typed("30").tappedElsewhere()!!.asking)
    }

    @Test fun `tapping elsewhere with no change just closes the box`() {
        assertEquals(null, start.tappedElsewhere())
        assertEquals(null, start.typed("9").typed("7").tappedElsewhere())
    }

    @Test fun `typing again puts the question away`() {
        assertFalse(start.typed("30").tappedElsewhere()!!.typed("31").asking)
    }
}
