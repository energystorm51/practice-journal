package dev.practicejournal.core.goals.model

/** The limits the rules enforce, public so the screens can show them in messages. */
object GoalLimits {
    /** The longest goal name, in characters (a Chinese character counts as one). */
    const val MAX_NAME_LENGTH = 20

    /** The largest daily target, and the largest count the number box takes. */
    const val MAX_COUNT = 99_999
}
