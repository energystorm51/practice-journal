package dev.practicejournal.core.goals.data

import androidx.room.Entity
import androidx.room.ForeignKey
import java.time.LocalDate

/** One change of a goal's daily target, applying from [effectiveFrom] on (spec §6.1). */
@Entity(
    tableName = "goal_target",
    primaryKeys = ["goalId", "effectiveFrom"],
    foreignKeys = [ForeignKey(entity = GoalEntity::class, parentColumns = ["id"], childColumns = ["goalId"])],
)
internal data class GoalTargetEntity(
    val goalId: Long,
    val effectiveFrom: LocalDate,
    val target: Int,
)
