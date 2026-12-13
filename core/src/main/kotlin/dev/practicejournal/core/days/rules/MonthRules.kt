package dev.practicejournal.core.days.rules

import dev.practicejournal.core.days.model.DayStatus
import dev.practicejournal.core.days.model.MonthView
import dev.practicejournal.core.goals.rules.GoalFacts
import java.time.LocalDate
import java.time.YearMonth

/** Every date of [yearMonth] built with [buildDay]; [counts] is by date, then goal id. */
internal fun month(
    yearMonth: YearMonth,
    today: LocalDate,
    goals: List<GoalFacts>,
    counts: Map<LocalDate, Map<Long, Int>>,
): MonthView {
    val days = (1..yearMonth.lengthOfMonth()).map { dayOfMonth ->
        val date = yearMonth.atDay(dayOfMonth)
        buildDay(date, today, goals, counts[date].orEmpty())
    }
    return MonthView(yearMonth, days, lotusCount = days.count { it.status == DayStatus.LOTUS })
}
