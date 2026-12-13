package dev.practicejournal.core.database

import android.content.Context
import androidx.room.Room

/**
 * The app's database as `app` sees it: something to open once and hand to the repositories.
 * The Room classes stay internal, so screens can't reach the tables directly.
 */
class PracticeDatabase internal constructor(internal val room: AppDatabase) {
    companion object {
        /** Opens (or creates) the database file. Call once per process, from AppContainer. */
        fun open(context: Context): PracticeDatabase =
            PracticeDatabase(
                Room.databaseBuilder(context, AppDatabase::class.java, "practice-journal.db")
                    .addMigrations(MIGRATION_1_2)
                    .build(),
            )
    }
}
