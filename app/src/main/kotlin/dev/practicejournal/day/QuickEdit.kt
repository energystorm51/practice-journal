package dev.practicejournal.day

/**
 * Quick edit (spec §3.2): the one count opened by a double-tap, before 完成 saves it. [saved]
 * is what ↶ puts back. [asking] is true while the 有未保存的修改 banner waits for an answer.
 * The box only accepts up to five digits, so [draft] is always a count; blank is 0.
 */
data class QuickEdit(val goalId: Long, val saved: Int, val draft: String, val asking: Boolean = false) {

    val count: Int get() = draft.toIntOrNull() ?: 0

    val hasChanges: Boolean get() = count != saved

    /** Typing again puts the banner away; the next tap off the box asks afresh. */
    fun typed(text: String): QuickEdit = copy(draft = text, asking = false)

    /** A tap off the box: ask about a change, or close the box (null) when there's none. */
    fun tappedElsewhere(): QuickEdit? = if (hasChanges) copy(asking = true) else null

    companion object {
        fun start(goalId: Long, saved: Int) = QuickEdit(goalId, saved, saved.toString())
    }
}
