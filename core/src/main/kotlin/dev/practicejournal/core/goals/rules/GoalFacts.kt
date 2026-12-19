package dev.practicejournal.core.goals.rules

import dev.practicejournal.core.goals.model.PracticeType
import java.time.LocalDate

/** Everything stored about a goal, as the rules need it: its row plus its name and target histories. */
internal data class GoalFacts(
    val id: Long,
    val type: PracticeType,
    val names: List<NameChange>,
    val startDate: LocalDate,
    val deletedDate: LocalDate?,
    val history: List<TargetChange>,
    /** Its place within its type (spec §4.4). */
    val sortOrder: Int = 0,
)
