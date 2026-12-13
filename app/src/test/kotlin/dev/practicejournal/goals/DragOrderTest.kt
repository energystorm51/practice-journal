package dev.practicejournal.goals

import org.junit.Assert.assertEquals
import org.junit.Test

/** Where a dragged goal lands (spec §4.4). Three goals, each 100 px tall. */
class DragOrderTest {

    private val heights = mapOf(1L to 100, 2L to 100, 3L to 100)
    private val order = listOf(1L, 2L, 3L)

    @Test fun `less than halfway over a neighbour stays put`() =
        assertEquals(DragPosition(order, -49f), dragTo(order, 3L, -49f, heights))

    @Test fun `exactly halfway stays put instead of swapping back and forth`() =
        assertEquals(DragPosition(order, -50f), dragTo(order, 3L, -50f, heights))

    @Test fun `past halfway swaps and keeps the rest of the offset`() =
        assertEquals(DragPosition(listOf(1L, 3L, 2L), 49f), dragTo(order, 3L, -51f, heights))

    @Test fun `a long drag passes several goals`() =
        assertEquals(DragPosition(listOf(2L, 3L, 1L), 60f), dragTo(order, 1L, 260f, heights))

    @Test fun `it can't go past the ends`() =
        assertEquals(DragPosition(order, -500f), dragTo(order, 1L, -500f, heights))
}
