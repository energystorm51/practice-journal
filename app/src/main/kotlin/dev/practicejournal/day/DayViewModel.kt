package dev.practicejournal.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.practicejournal.PracticeJournalApp
import dev.practicejournal.core.days.DaysRepository
import dev.practicejournal.core.days.model.DayView
import dev.practicejournal.core.days.model.GoalDay
import dev.practicejournal.core.days.model.GoalGroup
import dev.practicejournal.navigation.DAY_DATE_ARG
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Everything the day screen draws. */
data class DayUiState(
    val date: LocalDate,
    val loading: Boolean = true,
    /** False on today: ‹ › never goes past today. */
    val canGoNext: Boolean = false,
    val met: Int = 0,
    val total: Int = 0,
    /** In edit mode, the ring and the ticks follow the boxes, not what's saved. */
    val groups: List<GoalGroup> = emptyList(),
    val untick: UntickState? = null,
    /** Non-null in edit mode (spec §3.2): each box's text by goal id. */
    val drafts: Map<Long, String>? = null,
    /** In edit mode, whether any box differs from what's saved. */
    val hasChanges: Boolean = false,
    /** Non-null while a double-tapped count is open (quick edit, spec §3.2). */
    val quick: QuickEdit? = null,
    /** Goes up each time you finish today here; the ring plays the gold sparkle on each new value. */
    val celebration: Int = 0,
) {
    val editing: Boolean get() = drafts != null
}

/** The open untick dialog. Nothing is saved until it's confirmed. */
data class UntickState(val goal: GoalDay, val error: Boolean = false)

class DayViewModel(private val date: LocalDate, private val days: DaysRepository) : ViewModel() {

    private val untick = MutableStateFlow<UntickState?>(null)
    private val edit = MutableStateFlow<CountEdit?>(null)
    private val quick = MutableStateFlow<QuickEdit?>(null)

    /** The saved day with its finish count, from one stream so the lotus and the sparkle arrive together. */
    private val saved: Flow<Saved> =
        days.day(date)
            .runningFold<DayView, Saved?>(null) { last, day ->
                Saved(day, nextCelebration(last?.celebration ?: 0, last?.day?.status, day.status))
            }
            .filterNotNull()

    private data class Saved(val day: DayView, val celebration: Int)

    val state: StateFlow<DayUiState> =
        combine(saved, days.today, untick, edit, quick) { (saved, celebration), today, untick, edit, quick ->
            val day = when {
                edit != null -> saved.withCounts(edit.counts)
                quick != null -> saved.withCounts(mapOf(quick.goalId to quick.count))
                else -> saved
            }
            DayUiState(
                date = date,
                loading = false,
                canGoNext = date < today,
                met = day.met,
                total = day.total,
                groups = day.groups,
                untick = untick,
                drafts = edit?.drafts,
                hasChanges = edit?.hasChanges == true,
                quick = quick,
                celebration = celebration,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DayUiState(date))

    /** ✎: every count becomes a box, starting from what's saved. */
    fun onEdit() {
        val goals = state.value.groups.flatMap { it.goals }
        edit.value = CountEdit.start(goals.associate { it.goalId to it.count })
    }

    fun onDraftTyped(goalId: Long, text: String) {
        edit.update { it?.typed(goalId, text) }
    }

    /** 保存: writes the boxes that changed, all at once, then leaves edit mode. */
    fun onSave() {
        val open = edit.value ?: return
        viewModelScope.launch {
            if (!open.hasChanges || days.setCounts(date, open.changed)) edit.value = null
        }
    }

    /** Leaves edit mode and drops whatever the boxes hold. */
    fun onDiscard() {
        edit.value = null
    }

    /** A double-tap on a count: a box on that row alone, unless a box is already open. */
    fun onQuickEdit(goalId: Long) {
        if (edit.value != null || quick.value != null) return
        val goal = state.value.groups.flatMap { it.goals }.firstOrNull { it.goalId == goalId } ?: return
        quick.value = QuickEdit.start(goalId, goal.count)
    }

    fun onQuickTyped(text: String) {
        quick.update { it?.typed(text) }
    }

    /** 完成, or 保存 on the banner: writes the count if it changed, closes the box, then [then]. */
    fun onQuickSave(then: () -> Unit = {}) {
        val open = quick.value ?: return
        viewModelScope.launch {
            if (!open.hasChanges || days.setCounts(date, mapOf(open.goalId to open.draft))) {
                quick.value = null
                then()
            }
        }
    }

    /** ↶, Back, or 放弃 on the banner: closes the box and keeps the saved count. */
    fun onQuickUndo() {
        quick.value = null
    }

    /** A tap off the box: asks about a change (the banner), or just closes the box. */
    fun onQuickTappedElsewhere() {
        quick.update { it?.tappedElsewhere() }
    }

    fun onTick(goalId: Long) {
        viewModelScope.launch { days.tick(date, goalId) }
    }

    fun onUntick(goalId: Long) {
        untick.value = state.value.groups.flatMap { it.goals }.firstOrNull { it.goalId == goalId }?.let(::UntickState)
    }

    fun onUntickConfirm(text: String) {
        val open = untick.value ?: return
        viewModelScope.launch {
            val saved = days.untick(date, open.goal.goalId, text)
            untick.update { if (saved) null else it?.copy(error = true) }
        }
    }

    fun onUntickCancel() {
        untick.value = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val date = LocalDate.parse(createSavedStateHandle().get<String>(DAY_DATE_ARG))
                DayViewModel(date, (this[APPLICATION_KEY] as PracticeJournalApp).container.days)
            }
        }
    }
}
