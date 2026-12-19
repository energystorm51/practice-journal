package dev.practicejournal.core.goals.data

import androidx.room.Entity
import androidx.room.ForeignKey
import java.time.LocalDate

/** One name a goal goes by, from [effectiveFrom] on (spec §6.1). Past days keep their name. */
@Entity(
    tableName = "goal_name",
    primaryKeys = ["goalId", "effectiveFrom"],
    foreignKeys = [ForeignKey(entity = GoalEntity::class, parentColumns = ["id"], childColumns = ["goalId"])],
)
internal data class GoalNameEntity(
    val goalId: Long,
    val effectiveFrom: LocalDate,
    val name: String,
)
