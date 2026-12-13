package dev.practicejournal.core.database

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Version 1 → 2: goals get a place within their type (spec §4.4). Existing goals keep the
 * order they were added in, by taking their id as their place.
 */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE goal ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
        connection.execSQL("UPDATE goal SET sortOrder = id")
    }
}
