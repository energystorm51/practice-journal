package dev.practicejournal.core.goals.rules

import dev.practicejournal.core.days.rules.isDone
import java.time.LocalDate

/** One row of a goal's target history: [target] applies from [effectiveFrom] on. */
internal data class TargetChange(val effectiveFrom: LocalDate, val target: Int)

/** The target on [date]: the latest change on or before it, or null before the first. */
internal fun targetOn(history: List<TargetChange>, date: LocalDate): Int? =
    history.filter { it.effectiveFrom <= date }.maxByOrNull { it.effectiveFrom }?.target

/** One row of a goal's name history: [name] applies from [effectiveFrom] on. */
internal data class NameChange(val effectiveFrom: LocalDate, val name: String)

/** The name on [date]: the latest rename on or before it, or null before the first. */
internal fun nameOn(history: List<NameChange>, date: LocalDate): String? =
    history.filter { it.effectiveFrom <= date }.maxByOrNull { it.effectiveFrom }?.name

/**
 * The day an edit to a goal's name or target takes effect (spec §3.1): today, or tomorrow
 * once today's target is met, so a finished goal reads today as it was finished.
 */
internal fun editTakesEffect(today: LocalDate, todaysCount: Int, todaysTarget: Int): LocalDate =
    if (isDone(todaysCount, todaysTarget)) today.plusDays(1) else today

/** A goal is due on [date] from its start until the day it was deleted from (spec §3.1). */
internal fun isDue(startDate: LocalDate, deletedDate: LocalDate?, date: LocalDate): Boolean =
    startDate <= date && (deletedDate == null || date < deletedDate)

/**
 * Reordering goals within a type (spec §4.4): the goals keep the places they held between
 * them, handed out in [newOrder], so other types and deleted goals keep theirs. [places] is
 * each goal's current place. Null if [newOrder] isn't exactly those goals.
 */
internal fun reorderedPlaces(places: Map<Long, Int>, newOrder: List<Long>): Map<Long, Int>? {
    if (newOrder.size != places.size || newOrder.toSet() != places.keys) return null
    return newOrder.zip(places.values.sorted()).toMap()
}

/** Any work today keeps the goal on today; otherwise it goes from today (spec §3.1). */
internal fun deletionDate(today: LocalDate, todaysCount: Int): LocalDate =
    if (todaysCount > 0) today.plusDays(1) else today
