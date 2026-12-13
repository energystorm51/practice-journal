package dev.practicejournal.core.reasons.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One reason in the editable list; [hidden] removes it from the picker only (spec §3.5). Used from Stage 3. */
@Entity(tableName = "reason")
internal data class ReasonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val hidden: Boolean = false,
)
