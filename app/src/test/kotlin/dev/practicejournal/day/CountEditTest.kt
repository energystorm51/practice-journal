package dev.practicejournal.day

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Edit mode's unsaved boxes (spec §3.2). Goal 1 has 7, goal 2 has 0. */
class CountEditTest {

    private val start = CountEdit.start(mapOf(1L to 7, 2L to 0))

    @Test fun `each box starts with its saved count`() {
        assertEquals(mapOf(1L to "7", 2L to "0"), start.drafts)
        assertFalse(start.hasChanges)
    }

    @Test fun `typing changes only that box`() {
        val edit = start.typed(1L, "12")
        assertEquals(mapOf(1L to "12", 2L to "0"), edit.drafts)
        assertEquals(mapOf(1L to "12"), edit.changed)
        assertTrue(edit.hasChanges)
    }

    @Test fun `a cleared box counts as 0`() {
        val edit = start.typed(1L, "").typed(2L, "")
        assertEquals(mapOf(1L to 0, 2L to 0), edit.counts)
        assertEquals(mapOf(1L to ""), edit.changed)
    }

    @Test fun `typing the saved count back is no change`() {
        assertFalse(start.typed(1L, "9").typed(1L, "7").hasChanges)
    }
}
