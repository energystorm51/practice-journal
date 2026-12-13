package dev.practicejournal.core.days.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import dev.practicejournal.core.reasons.data.ReasonEntity
import java.time.LocalDate

/**
 * A reason picked for a missed day, with its label as it was when picked (spec §3.5).
 * Created in Stage 1 so later stages need no migration; first used in Stage 5.
 */
@Entity(
    tableName = "day_reason",
    primaryKeys = ["date", "reasonId"],
    foreignKeys = [ForeignKey(entity = ReasonEntity::class, parentColumns = ["id"], childColumns = ["reasonId"])],
    indices = [Index("reasonId")],
)
internal data class DayReasonEntity(
    val date: LocalDate,
    val reasonId: Long,
    val label: String,
)
