package dev.practicejournal.core.goals.rules

import dev.practicejournal.core.days.rules.MAX_COUNT
import dev.practicejournal.core.goals.model.GoalProblem

/** The longest goal name, in characters (a Chinese character counts as one). */
internal const val MAX_NAME_LENGTH = 20

/** A daily target is a whole number from 1 to [MAX_COUNT], or null. */
internal fun parseTarget(text: String): Int? {
    val trimmed = text.trim()
    if (trimmed.isEmpty() || !trimmed.all { it in '0'..'9' }) return null
    return trimmed.toIntOrNull()?.takeIf { it in 1..MAX_COUNT }
}

/** What stops a goal from being saved. The name is trimmed first; two goals may share a name. */
internal fun goalProblems(name: String, targetText: String): Set<GoalProblem> = buildSet {
    val trimmed = name.trim()
    when {
        trimmed.isEmpty() -> add(GoalProblem.NAME_MISSING)
        trimmed.codePointCount(0, trimmed.length) > MAX_NAME_LENGTH -> add(GoalProblem.NAME_TOO_LONG)
    }
    if (parseTarget(targetText) == null) add(GoalProblem.TARGET_INVALID)
}
