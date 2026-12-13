package dev.practicejournal.core.days.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** The note for a missed day, at most one per day. Created in Stage 1, used from Stage 5. */
@Entity(tableName = "day_note")
internal data class DayNoteEntity(
    @PrimaryKey val date: LocalDate,
    val note: String,
)
