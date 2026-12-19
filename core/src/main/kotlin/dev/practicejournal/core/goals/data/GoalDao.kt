package dev.practicejournal.core.goals.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import dev.practicejournal.core.goals.model.PracticeType
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class GoalDao {
    @Insert
    abstract suspend fun insertGoal(goal: GoalEntity): Long

    /** A goal with its first name and target, all from [start]. It goes after every other goal. */
    @Transaction
    open suspend fun insertGoalWithTarget(type: PracticeType, name: String, start: LocalDate, target: Int): Long {
        val id = insertGoal(GoalEntity(type = type, startDate = start, sortOrder = lastSortOrder() + 1))
        upsertName(GoalNameEntity(id, start, name))
        upsertTarget(GoalTargetEntity(id, start, target))
        return id
    }

    /** Adds a target change, or replaces one on the same day: the last change of a day wins. */
    @Upsert
    abstract suspend fun upsertTarget(target: GoalTargetEntity)

    @Upsert
    abstract suspend fun upsertName(name: GoalNameEntity)

    @Query("DELETE FROM goal_target WHERE goalId = :goalId AND effectiveFrom > :date")
    abstract suspend fun deleteTargetsAfter(goalId: Long, date: LocalDate)

    @Query("DELETE FROM goal_name WHERE goalId = :goalId AND effectiveFrom > :date")
    abstract suspend fun deleteNamesAfter(goalId: Long, date: LocalDate)

    /** [target] from [from] on, replacing any change still waiting after it. */
    @Transaction
    open suspend fun changeTarget(goalId: Long, from: LocalDate, target: Int) {
        deleteTargetsAfter(goalId, from)
        upsertTarget(GoalTargetEntity(goalId, from, target))
    }

    /** [name] from [from] on, replacing any rename still waiting after it. */
    @Transaction
    open suspend fun changeName(goalId: Long, from: LocalDate, name: String) {
        deleteNamesAfter(goalId, from)
        upsertName(GoalNameEntity(goalId, from, name))
    }

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM goal")
    abstract suspend fun lastSortOrder(): Int

    @Query("UPDATE goal SET sortOrder = :sortOrder WHERE id = :id")
    abstract suspend fun setSortOrder(id: Long, sortOrder: Int)

    /** Several goals' places at once, all or none. */
    @Transaction
    open suspend fun setSortOrders(places: Map<Long, Int>) {
        places.forEach { (id, place) -> setSortOrder(id, place) }
    }

    @Query("UPDATE goal SET deletedDate = :date WHERE id = :id")
    abstract suspend fun setDeletedDate(id: Long, date: LocalDate)

    /** Every goal, deleted ones included, because past days still show them. */
    @Query("SELECT * FROM goal ORDER BY id")
    abstract fun goals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goal_target ORDER BY goalId, effectiveFrom")
    abstract fun targets(): Flow<List<GoalTargetEntity>>

    @Query("SELECT * FROM goal_name ORDER BY goalId, effectiveFrom")
    abstract fun names(): Flow<List<GoalNameEntity>>
}
