package dev.practicejournal.core.goals.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface GoalDao {
    @Insert
    suspend fun insertGoal(goal: GoalEntity): Long

    /** Every goal, deleted ones included, because past days still show them. */
    @Query("SELECT * FROM goal ORDER BY id")
    fun goals(): Flow<List<GoalEntity>>
}
