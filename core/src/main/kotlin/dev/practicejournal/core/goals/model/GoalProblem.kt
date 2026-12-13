package dev.practicejournal.core.goals.model

/** Why a goal can't be saved yet. The add and edit sheet shows one message for each. */
enum class GoalProblem {
    NAME_MISSING,
    NAME_TOO_LONG,
    TARGET_INVALID,
}
