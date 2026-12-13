package dev.practicejournal.day

/**
 * Edit mode's boxes before 保存 (spec §3.2): what each box holds, by goal id, next to the
 * saved counts. The boxes only accept up to five digits, so every draft is a count; blank is 0.
 */
data class CountEdit(private val saved: Map<Long, Int>, val drafts: Map<Long, String>) {

    /** What each box means, for the ring and the ticks while editing. */
    val counts: Map<Long, Int> get() = drafts.mapValues { (_, text) -> text.toIntOrNull() ?: 0 }

    /** The boxes that differ from what's saved: the ones 保存 writes. */
    val changed: Map<Long, String> get() = drafts.filter { (id, _) -> counts[id] != saved[id] }

    val hasChanges: Boolean get() = changed.isNotEmpty()

    fun typed(goalId: Long, text: String): CountEdit = copy(drafts = drafts + (goalId to text))

    companion object {
        fun start(saved: Map<Long, Int>) = CountEdit(saved, saved.mapValues { (_, count) -> count.toString() })
    }
}
