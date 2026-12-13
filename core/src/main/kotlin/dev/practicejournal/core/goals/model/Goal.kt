package dev.practicejournal.core.goals.model

/** A goal as 功课 lists it: what it is and its target from today on. */
data class Goal(
    val id: Long,
    val type: PracticeType,
    val name: String,
    val target: Int,
)
