package dev.practicejournal.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.practicejournal.core.days.data.CountDao
import dev.practicejournal.core.days.data.DayNoteEntity
import dev.practicejournal.core.days.data.DayReasonEntity
import dev.practicejournal.core.days.data.GoalCountEntity
import dev.practicejournal.core.goals.data.GoalDao
import dev.practicejournal.core.goals.data.GoalEntity
import dev.practicejournal.core.goals.data.GoalNameEntity
import dev.practicejournal.core.goals.data.GoalTargetEntity
import dev.practicejournal.core.reasons.data.ReasonEntity

/**
 * The one database every feature shares. All six tables exist from version 1. Every schema
 * change ships with a migration in Migrations.kt and its test; destructive migrations are
 * never allowed (spec §6.1). Version 2 added the goals' sort order; version 3 gave names a
 * history, goal_name.
 */
@Database(
    entities = [
        GoalEntity::class,
        GoalTargetEntity::class,
        GoalNameEntity::class,
        GoalCountEntity::class,
        ReasonEntity::class,
        DayReasonEntity::class,
        DayNoteEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
@TypeConverters(Converters::class)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun goalDao(): GoalDao

    abstract fun countDao(): CountDao
}
