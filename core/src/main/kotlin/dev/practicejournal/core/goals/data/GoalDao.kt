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

    /** A goal and its first target, both from [start]. It goes after every other goal. */
    @Transaction
    open suspend fun insertGoalWithTarget(type: PracticeType, name: String, start: LocalDate, target: Int): Long {
        val id = insertGoal(GoalEntity(type = type, name = name, startDate = start, sortOrder = lastSortOrder() + 1))
        upsertTarget(GoalTargetEntity(id, start, target))
        return id
    }

    /** Adds a target change, or replaces one on the same day: the last change of a day wins. */
    @Upsert
    abstract suspend fun upsertTarget(target: GoalTargetEntity)

    @Query("UPDATE goal SET name = :name WHERE id = :id")
    abstract suspend fun updateName(id: Long, name: String)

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
}
