package dev.practicejournal.core.goals

import androidx.room.withTransaction
import dev.practicejournal.core.database.AppDatabase
import dev.practicejournal.core.database.PracticeDatabase
import dev.practicejournal.core.goals.data.GoalNameEntity
import dev.practicejournal.core.goals.data.GoalTargetEntity
import dev.practicejournal.core.goals.model.Goal
import dev.practicejournal.core.goals.model.GoalProblem
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.core.goals.rules.NameChange
import dev.practicejournal.core.goals.rules.TargetChange
import dev.practicejournal.core.goals.rules.deletionDate
import dev.practicejournal.core.goals.rules.editTakesEffect
import dev.practicejournal.core.goals.rules.goalProblems
import dev.practicejournal.core.goals.rules.nameOn
import dev.practicejournal.core.goals.rules.parseTarget
import dev.practicejournal.core.goals.rules.reorderedPlaces
import dev.practicejournal.core.goals.rules.targetOn
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

/**
 * The goals in 功课: add, edit and delete them (spec §3.1). Edits take effect from today, or
 * from tomorrow once today's target is met.
 */
class GoalsRepository internal constructor(
    private val db: AppDatabase,
    private val today: Flow<LocalDate>,
) {
    constructor(database: PracticeDatabase, today: Flow<LocalDate>) : this(database.room, today)

    private val goalDao = db.goalDao()

    /** Goals not deleted, by type and then in the order set (spec §4.4), each with today's name and target. */
    val activeGoals: Flow<List<Goal>> =
        combine(goalDao.goals(), goalDao.names(), goalDao.targets(), today) { goals, names, targets, today ->
            val nameHistory = names.namesByGoal()
            val history = targets.historyByGoal()
            goals.filter { it.deletedDate == null }
                .sortedWith(compareBy({ it.type }, { it.sortOrder }, { it.id }))
                .mapNotNull { goal ->
                    val name = nameOn(nameHistory[goal.id].orEmpty(), today) ?: return@mapNotNull null
                    val target = targetOn(history[goal.id].orEmpty(), today) ?: return@mapNotNull null
                    Goal(goal.id, goal.type, name, target)
                }
        }

    /** What stops this goal from being saved; empty when it can be. */
    fun problems(name: String, targetText: String): Set<GoalProblem> = goalProblems(name, targetText)

    /** Adds a goal that counts from today. Returns its problems instead if it can't be saved. */
    suspend fun add(type: PracticeType, name: String, targetText: String): Set<GoalProblem> {
        val problems = goalProblems(name, targetText)
        if (problems.isEmpty()) {
            goalDao.insertGoalWithTarget(type, name.trim(), today.first(), parseTarget(targetText)!!)
        }
        return problems
    }

    /**
     * Saves the add/edit sheet for an existing goal, which shows today's name and target. What
     * changed applies from today, or from tomorrow if today's target is already met, so a
     * finished day keeps the goal as it was finished. Past days keep theirs. A changed field
     * replaces any change of it still waiting for tomorrow; an unchanged one leaves it be.
     */
    suspend fun edit(goalId: Long, name: String, targetText: String): Set<GoalProblem> {
        val problems = goalProblems(name, targetText)
        if (problems.isNotEmpty()) return problems
        val today = today.first()
        val newName = name.trim()
        val newTarget = parseTarget(targetText)!!
        db.withTransaction {
            val todaysName = nameOn(goalDao.names().first().namesByGoal()[goalId].orEmpty(), today)
            val todaysTarget = targetOn(goalDao.targets().first().historyByGoal()[goalId].orEmpty(), today) ?: return@withTransaction
            val from = editTakesEffect(today, db.countDao().count(goalId, today) ?: 0, todaysTarget)
            if (newName != todaysName) goalDao.changeName(goalId, from, newName)
            if (newTarget != todaysTarget) goalDao.changeTarget(goalId, from, newTarget)
        }
        return problems
    }

    /**
     * Puts a type's goals in [orderedIds] order, on 功课 and on every day. False, and nothing
     * changed, unless [orderedIds] is exactly that type's goals in 功课.
     */
    suspend fun reorder(type: PracticeType, orderedIds: List<Long>): Boolean {
        val places = goalDao.goals().first()
            .filter { it.type == type && it.deletedDate == null }
            .associate { it.id to it.sortOrder }
        val reordered = reorderedPlaces(places, orderedIds) ?: return false
        goalDao.setSortOrders(reordered)
        return true
    }

    /** Takes the goal off 功课. Past days keep it, and today keeps it if it has any count. */
    suspend fun delete(goalId: Long) {
        val today = today.first()
        val todaysCount = db.countDao().count(goalId, today) ?: 0
        goalDao.setDeletedDate(goalId, deletionDate(today, todaysCount))
    }
}

internal fun List<GoalTargetEntity>.historyByGoal(): Map<Long, List<TargetChange>> =
    groupBy({ it.goalId }, { TargetChange(it.effectiveFrom, it.target) })

internal fun List<GoalNameEntity>.namesByGoal(): Map<Long, List<NameChange>> =
    groupBy({ it.goalId }, { NameChange(it.effectiveFrom, it.name) })
