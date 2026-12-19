package dev.practicejournal.core.goals.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.practicejournal.core.goals.model.PracticeType
import java.time.LocalDate

/**
 * A goal (spec §6.1). Its name and target live in their own histories, goal_name and goal_target. It is never removed: deleting sets [deletedDate], so past days keep it.
 * [sortOrder] places it within its type: lower first, and a new goal goes last.
 */
@Entity(tableName = "goal")
internal data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "practiceType") val type: PracticeType,
    val startDate: LocalDate,
    val deletedDate: LocalDate? = null,
    @ColumnInfo(defaultValue = "0") val sortOrder: Int = 0,
)
