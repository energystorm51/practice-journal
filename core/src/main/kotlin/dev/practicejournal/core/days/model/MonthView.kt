package dev.practicejournal.core.days.model

import java.time.YearMonth

/** A month as 日历 shows it: every date, and how many were lotus days (本月圆满 N 天). */
data class MonthView(
    val yearMonth: YearMonth,
    val days: List<DayView>,
    val lotusCount: Int,
)
