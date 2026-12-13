package dev.practicejournal.core.days.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
internal interface CountDao {
    /** Creates the day's row on first entry, then updates it. */
    @Upsert
    suspend fun upsert(count: GoalCountEntity)

    /** Several at once, in one transaction: all are saved or none. */
    @Upsert
    suspend fun upsertAll(counts: List<GoalCountEntity>)

    @Query("SELECT count FROM goal_count WHERE goalId = :goalId AND date = :date")
    suspend fun count(goalId: Long, date: LocalDate): Int?

    @Query("SELECT * FROM goal_count WHERE date = :date")
    fun countsOn(date: LocalDate): Flow<List<GoalCountEntity>>

    @Query("SELECT * FROM goal_count WHERE date BETWEEN :from AND :to")
    fun countsBetween(from: LocalDate, to: LocalDate): Flow<List<GoalCountEntity>>

    @Query("SELECT * FROM goal_count ORDER BY date, goalId")
    fun allCounts(): Flow<List<GoalCountEntity>>
}
