package dev.practicejournal.goals

import kotlin.math.abs

/** The order of a card's goals during a drag, and how far the dragged one sits from its slot. */
internal data class DragPosition(val order: List<Long>, val offset: Float)

/**
 * Where [dragged] lands when it's [offset] px from its slot in [order] (spec §4.4). It swaps
 * with a neighbour once it's more than halfway over it, by [heights] in px, and keeps the rest
 * of the offset. Exactly halfway doesn't swap: otherwise it would swap back and forth forever.
 */
internal fun dragTo(order: List<Long>, dragged: Long, offset: Float, heights: Map<Long, Int>): DragPosition {
    var list = order
    var rest = offset
    while (true) {
        val i = list.indexOf(dragged)
        val neighbour = when {
            i < 0 -> break
            rest > 0 && i < list.lastIndex -> i + 1
            rest < 0 && i > 0 -> i - 1
            else -> break
        }
        val step = heights[list[neighbour]]?.toFloat() ?: break
        // Each swap moves the offset towards 0 by more than half its size, so this ends.
        if (step <= 0f || abs(rest) <= step / 2) break
        list = list.toMutableList().apply { add(neighbour, removeAt(i)) }
        rest += if (neighbour > i) -step else step
    }
    return DragPosition(list, rest)
}
