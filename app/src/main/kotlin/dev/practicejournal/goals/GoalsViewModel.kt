package dev.practicejournal.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.practicejournal.PracticeJournalApp
import dev.practicejournal.core.goals.GoalsRepository
import dev.practicejournal.core.goals.model.Goal
import dev.practicejournal.core.goals.model.GoalProblem
import dev.practicejournal.core.goals.model.PracticeType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Everything 功课 draws. */
data class GoalsUiState(
    val loading: Boolean = true,
    val groups: List<GoalsGroup> = emptyList(),
    val editor: GoalEditor? = null,
    val confirmDelete: Goal? = null,
)

data class GoalsGroup(val type: PracticeType, val goals: List<Goal>)

/** The add or edit sheet. [goalId] is null when adding; the type can only be picked then. */
data class GoalEditor(
    val goalId: Long?,
    val type: PracticeType,
    val name: String,
    val targetText: String,
    val problems: Set<GoalProblem>,
    /** Problems show only after the first save attempt, so an empty form isn't all red. */
    val showProblems: Boolean = false,
)

class GoalsViewModel(private val goals: GoalsRepository) : ViewModel() {

    private val editor = MutableStateFlow<GoalEditor?>(null)
    private val confirmDelete = MutableStateFlow<Goal?>(null)

    val state: StateFlow<GoalsUiState> =
        combine(goals.activeGoals, editor, confirmDelete) { active, editor, confirm ->
            GoalsUiState(
                loading = false,
                groups = active.groupBy { it.type }.map { (type, list) -> GoalsGroup(type, list) },
                editor = editor,
                confirmDelete = confirm,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalsUiState())

    fun onAdd() {
        editor.value = GoalEditor(null, PracticeType.NIANJING, "", "", goals.problems("", ""))
    }

    fun onEdit(goal: Goal) {
        val target = goal.target.toString()
        editor.value = GoalEditor(goal.id, goal.type, goal.name, target, goals.problems(goal.name, target))
    }

    /** A type's goals after a drag (spec §4.4). */
    fun onReorder(type: PracticeType, orderedIds: List<Long>) {
        viewModelScope.launch { goals.reorder(type, orderedIds) }
    }

    fun onTypeChange(type: PracticeType) = editor.update { it?.copy(type = type) }

    fun onNameChange(name: String) =
        editor.update { it?.copy(name = name, problems = goals.problems(name, it.targetText)) }

    fun onTargetChange(text: String) =
        editor.update { it?.copy(targetText = text, problems = goals.problems(it.name, text)) }

    fun onSave() {
        val form = editor.value ?: return
        viewModelScope.launch {
            val problems = if (form.goalId == null) {
                goals.add(form.type, form.name, form.targetText)
            } else {
                goals.edit(form.goalId, form.name, form.targetText)
            }
            editor.value = if (problems.isEmpty()) null else form.copy(problems = problems, showProblems = true)
        }
    }

    fun onDismissSheet() {
        editor.value = null
    }

    /** Delete is offered in the edit sheet and always asks first (spec §4.4). */
    fun onDelete() {
        val id = editor.value?.goalId ?: return
        confirmDelete.value = state.value.groups.flatMap { it.goals }.firstOrNull { it.id == id }
    }

    fun onDeleteConfirm() {
        val goal = confirmDelete.value ?: return
        viewModelScope.launch {
            goals.delete(goal.id)
            confirmDelete.value = null
            editor.value = null
        }
    }

    fun onDeleteCancel() {
        confirmDelete.value = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { GoalsViewModel((this[APPLICATION_KEY] as PracticeJournalApp).container.goals) }
        }
    }
}
