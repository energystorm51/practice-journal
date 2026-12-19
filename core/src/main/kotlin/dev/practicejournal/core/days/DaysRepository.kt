package dev.practicejournal.core.days

import dev.practicejournal.core.database.AppDatabase
import dev.practicejournal.core.database.PracticeDatabase
import dev.practicejournal.core.days.data.GoalCountEntity
import dev.practicejournal.core.days.model.DayView
import dev.practicejournal.core.days.model.MonthView
import dev.practicejournal.core.days.rules.buildDay
import dev.practicejournal.core.days.rules.month
import dev.practicejournal.core.days.rules.parseTyped
import dev.practicejournal.core.days.rules.streak
import dev.practicejournal.core.days.rules.tickedCount
import dev.practicejournal.core.days.rules.untickAllowed
import dev.practicejournal.core.goals.historyByGoal
import dev.practicejournal.core.goals.namesByGoal
import dev.practicejournal.core.goals.rules.GoalFacts
import dev.practicejournal.core.goals.rules.targetOn
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

/**
 * Days as the day screen and 日历 see them, and the counts recorded on them (spec §3.2–3.4).
 * Every read is a Flow, so a change on one screen shows on all the others by itself.
 */
class DaysRepository internal constructor(
    private val db: AppDatabase,
    /** Today's date, moving at 00:00; screens use it to stop at today. */
    val today: Flow<LocalDate>,
) {
    constructor(database: PracticeDatabase, today: Flow<LocalDate>) : this(database.room, today)

    private val countDao = db.countDao()

    /** Every goal with its name and target histories, deleted goals included, because past days show them. */
    private val goalFacts: Flow<List<GoalFacts>> =
        combine(db.goalDao().goals(), db.goalDao().names(), db.goalDao().targets()) { goals, names, targets ->
            val nameHistory = names.namesByGoal()
            val history = targets.historyByGoal()
            goals.map {
                GoalFacts(
                    it.id, it.type, nameHistory[it.id].orEmpty(), it.startDate, it.deletedDate,
                    history[it.id].orEmpty(), it.sortOrder,
                )
            }
        }

    fun day(date: LocalDate): Flow<DayView> =
        combine(goalFacts, countDao.countsOn(date), today) { goals, counts, today ->
            buildDay(date, today, goals, counts.associate { it.goalId to it.count })
        }

    fun month(yearMonth: YearMonth): Flow<MonthView> =
        combine(goalFacts, countDao.countsBetween(yearMonth.atDay(1), yearMonth.atEndOfMonth()), today) {
                goals, counts, today ->
            month(yearMonth, today, goals, counts.byDate())
        }

    /** 连续 N 天: lotus days back from yesterday, plus today once it's a lotus. */
    val streak: Flow<Int> =
        combine(goalFacts, countDao.allCounts(), today) { goals, counts, today ->
            val byDate = counts.byDate()
            streak(today) { date -> buildDay(date, today, goals, byDate[date].orEmpty()).status }
        }

    /**
     * Saves what was typed in a goal's number box. Blank means 0. Returns false, and saves
     * nothing, for anything that isn't a count (the box then keeps its last good value) or
     * for a day after today.
     */
    suspend fun setCount(date: LocalDate, goalId: Long, text: String): Boolean {
        val count = parseTyped(text) ?: return false
        return save(date, goalId, count)
    }

    /**
     * Saves the edit mode's boxes, goal id to typed text, in one go (spec §3.2). False, and
     * nothing saved, if any text isn't a count or the day is after today.
     */
    suspend fun setCounts(date: LocalDate, texts: Map<Long, String>): Boolean {
        val counts = texts.mapValues { (_, text) -> parseTyped(text) ?: return false }
        if (date > today.first()) return false
        countDao.upsertAll(counts.map { (goalId, count) -> GoalCountEntity(goalId, date, count) })
        return true
    }

    /** Ticks a goal: its count becomes that day's target. */
    suspend fun tick(date: LocalDate, goalId: Long) {
        val target = targetFor(date, goalId) ?: return
        save(date, goalId, tickedCount(target))
    }

    /** Unticks with the real count, which must be below that day's target. False if it isn't. */
    suspend fun untick(date: LocalDate, goalId: Long, text: String): Boolean {
        val count = parseTyped(text) ?: return false
        val target = targetFor(date, goalId) ?: return false
        if (!untickAllowed(count, target)) return false
        return save(date, goalId, count)
    }

    private suspend fun targetFor(date: LocalDate, goalId: Long): Int? =
        goalFacts.first().singleOrNull { it.id == goalId }?.let { targetOn(it.history, date) }

    private suspend fun save(date: LocalDate, goalId: Long, count: Int): Boolean {
        if (date > today.first()) return false
        countDao.upsert(GoalCountEntity(goalId, date, count))
        return true
    }
}

private fun List<GoalCountEntity>.byDate(): Map<LocalDate, Map<Long, Int>> =
    groupBy { it.date }.mapValues { (_, rows) -> rows.associate { it.goalId to it.count } }
