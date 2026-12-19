package dev.practicejournal.core.days.rules

import dev.practicejournal.core.days.model.DayStatus
import dev.practicejournal.core.days.model.DayView
import dev.practicejournal.core.days.model.GoalDay
import dev.practicejournal.core.days.model.GoalGroup
import dev.practicejournal.core.goals.rules.GoalFacts
import dev.practicejournal.core.goals.rules.isDue
import dev.practicejournal.core.goals.rules.nameOn
import dev.practicejournal.core.goals.rules.targetOn
import java.time.LocalDate

/** A day's status from the goals due on it (spec §3.3). */
internal fun status(date: LocalDate, today: LocalDate, due: List<GoalDay>): DayStatus = when {
    date > today -> DayStatus.FUTURE
    due.isEmpty() -> DayStatus.NONE
    due.all { it.done } -> DayStatus.LOTUS
    date == today -> DayStatus.IN_PROGRESS
    else -> DayStatus.MISSED
}

/**
 * Builds [date] from the stored facts: which goals were due, the name and target each had that day,
 * and its count ([countsOnDate] by goal id; a missing row means 0).
 */
internal fun buildDay(
    date: LocalDate,
    today: LocalDate,
    goals: List<GoalFacts>,
    countsOnDate: Map<Long, Int>,
): DayView {
    val due = goals
        .filter { isDue(it.startDate, it.deletedDate, date) }
        .sortedWith(compareBy({ it.sortOrder }, { it.id }))
        .mapNotNull { goal ->
            val target = targetOn(goal.history, date) ?: return@mapNotNull null
            val name = nameOn(goal.names, date) ?: return@mapNotNull null
            val count = countsOnDate[goal.id] ?: 0
            GoalDay(goal.id, goal.type, name, target, count, isDone(count, target))
        }
    val groups = due.groupBy { it.type }
        .toSortedMap()
        .map { (type, rows) -> GoalGroup(type, rows) }
    return DayView(date, status(date, today, due), groups)
}
