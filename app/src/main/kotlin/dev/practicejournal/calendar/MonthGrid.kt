package dev.practicejournal.calendar

import java.time.YearMonth

/** Blank cells before day 1, because the grid starts on Monday (spec §4.1). */
fun leadingBlanks(month: YearMonth): Int = month.atDay(1).dayOfWeek.value - 1

/** How many week rows the month needs. */
fun weekRows(month: YearMonth): Int = (leadingBlanks(month) + month.lengthOfMonth() + 6) / 7
