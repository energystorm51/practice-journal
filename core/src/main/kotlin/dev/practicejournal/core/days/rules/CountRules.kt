package dev.practicejournal.core.days.rules

/** The largest count or target the app accepts. */
internal const val MAX_COUNT = 99_999

/** Only the count is stored; "done" is always worked out from it (spec §3.2). */
internal fun isDone(count: Int, target: Int): Boolean = count >= target

/** Ticking a goal sets its count to the target. */
internal fun tickedCount(target: Int): Int = target

/**
 * What the number box means: blank is 0, a whole number from 0 to [MAX_COUNT] is itself,
 * and anything else is null, so the box keeps its last good value.
 */
internal fun parseTyped(text: String): Int? {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return 0
    if (!trimmed.all { it in '0'..'9' }) return null
    return trimmed.toIntOrNull()?.takeIf { it <= MAX_COUNT }
}

/** Unticking asks for the real count, which must be below the target (spec §3.2). */
internal fun untickAllowed(n: Int, target: Int): Boolean = n in 0 until target
