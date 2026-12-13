package dev.practicejournal.core.days.model

import dev.practicejournal.core.goals.model.PracticeType
import java.time.LocalDate

/** One day as the day screen and the calendar see it. */
data class DayView(
    val date: LocalDate,
    val status: DayStatus,
    /** The goals due that day, grouped by type in [PracticeType] order. */
    val groups: List<GoalGroup>,
) {
    val goals: List<GoalDay> get() = groups.flatMap { it.goals }
    val met: Int get() = goals.count { it.done }
    val total: Int get() = goals.size
}

/** The goals of one type, in the order they were added. */
data class GoalGroup(val type: PracticeType, val goals: List<GoalDay>)

/** One goal on one day, with that day's target. */
data class GoalDay(
    val goalId: Long,
    val type: PracticeType,
    val name: String,
    val target: Int,
    val count: Int,
    val done: Boolean,
)
