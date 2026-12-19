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

/**
 * Version 2 → 3: names get a history, like targets (spec §3.1). Each goal's name becomes its
 * first name, from its start date, and the goal table is rebuilt without its name column.
 * Room turns foreign keys on only after migrating, so the rebuild checks them itself.
 */
internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `goal_name` (`goalId` INTEGER NOT NULL, `effectiveFrom` TEXT NOT NULL, " +
                "`name` TEXT NOT NULL, PRIMARY KEY(`goalId`, `effectiveFrom`), FOREIGN KEY(`goalId`) " +
                "REFERENCES `goal`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION )",
        )
        connection.execSQL("INSERT INTO goal_name (goalId, effectiveFrom, name) SELECT id, startDate, name FROM goal")
        connection.execSQL(
            "CREATE TABLE `_new_goal` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `practiceType` TEXT NOT NULL, " +
                "`startDate` TEXT NOT NULL, `deletedDate` TEXT, `sortOrder` INTEGER NOT NULL DEFAULT 0)",
        )
        connection.execSQL(
            "INSERT INTO _new_goal (id, practiceType, startDate, deletedDate, sortOrder) " +
                "SELECT id, practiceType, startDate, deletedDate, sortOrder FROM goal",
        )
        connection.execSQL("DROP TABLE goal")
        connection.execSQL("ALTER TABLE _new_goal RENAME TO goal")
        connection.prepare("PRAGMA foreign_key_check").use { check ->
            check(!check.step()) { "goal rebuild broke a foreign key in ${check.getText(0)}" }
        }
    }
}
