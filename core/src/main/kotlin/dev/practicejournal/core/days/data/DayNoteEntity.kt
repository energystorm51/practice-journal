package dev.practicejournal.core.days.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** The note for a missed day, at most one per day. */
@Entity(tableName = "day_note")
internal data class DayNoteEntity(
    @PrimaryKey val date: LocalDate,
    val note: String,
)
