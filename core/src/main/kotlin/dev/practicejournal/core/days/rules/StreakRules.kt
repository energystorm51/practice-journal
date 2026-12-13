package dev.practicejournal.core.days.rules

import dev.practicejournal.core.days.model.DayStatus
import java.time.LocalDate

/**
 * Consecutive lotus days counted back from yesterday, plus today if it's already a lotus
 * (spec §3.4). An unfinished today doesn't break it; a day with nothing due does. The loop
 * ends at the first goal at the latest, because days before it have nothing due.
 */
internal fun streak(today: LocalDate, statusOf: (LocalDate) -> DayStatus): Int {
    var days = 0
    var date = today.minusDays(1)
    while (statusOf(date) == DayStatus.LOTUS) {
        days++
        date = date.minusDays(1)
    }
    if (statusOf(today) == DayStatus.LOTUS) days++
    return days
}
