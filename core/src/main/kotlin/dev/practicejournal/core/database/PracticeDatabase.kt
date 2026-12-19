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
        fun open(context: Context): PracticeDatabase = open(context, "practice-journal.db")

        /** The same, on another file, so tests can open a file the way the app does. */
        internal fun open(context: Context, fileName: String): PracticeDatabase =
            PracticeDatabase(
                Room.databaseBuilder(context, AppDatabase::class.java, fileName)
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build(),
            )
    }
}
