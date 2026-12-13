package dev.practicejournal.core.days.model

/** How a day stands (spec §3.3). Always worked out, never stored. */
enum class DayStatus {
    /** No goals were due, for example before the first goal. Nothing is shown. */
    NONE,

    /** Every goal due that day was met. */
    LOTUS,

    /** Today, and not a lotus yet. */
    IN_PROGRESS,

    /** A past day that isn't a lotus. */
    MISSED,

    /** After today. Shown blank and can't be opened. */
    FUTURE,
}
