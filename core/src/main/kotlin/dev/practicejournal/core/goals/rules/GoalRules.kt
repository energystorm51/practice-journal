package dev.practicejournal.core.goals.rules

import java.time.LocalDate

/** One row of a goal's target history: [target] applies from [effectiveFrom] on. */
internal data class TargetChange(val effectiveFrom: LocalDate, val target: Int)

/** The target on [date]: the latest change on or before it, or null before the first. */
internal fun targetOn(history: List<TargetChange>, date: LocalDate): Int? =
    history.filter { it.effectiveFrom <= date }.maxByOrNull { it.effectiveFrom }?.target

/** A goal is due on [date] from its start until the day it was deleted from (spec §3.1). */
internal fun isDue(startDate: LocalDate, deletedDate: LocalDate?, date: LocalDate): Boolean =
    startDate <= date && (deletedDate == null || date < deletedDate)

/** Any work today keeps the goal on today; otherwise it goes from today (spec §3.1). */
internal fun deletionDate(today: LocalDate, todaysCount: Int): LocalDate =
    if (todaysCount > 0) today.plusDays(1) else today
