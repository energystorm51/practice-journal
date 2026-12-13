package dev.practicejournal.core.days.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import dev.practicejournal.core.goals.data.GoalEntity
import java.time.LocalDate

/** How many a goal got on one day. Created on first entry; a missing row means 0 (spec §6.1). */
@Entity(
    tableName = "goal_count",
    primaryKeys = ["goalId", "date"],
    foreignKeys = [ForeignKey(entity = GoalEntity::class, parentColumns = ["id"], childColumns = ["goalId"])],
    indices = [Index("date")],
)
internal data class GoalCountEntity(
    val goalId: Long,
    val date: LocalDate,
    val count: Int,
)
