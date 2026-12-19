package dev.practicejournal.core.database

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import dev.practicejournal.core.days.DaysRepository
import dev.practicejournal.core.goals.data.GoalEntity
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.core.testing.date
import dev.practicejournal.core.testing.fixedToday
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private const val MIGRATION_DB = "migration-test"

@RunWith(RobolectricTestRunner::class)
class DatabaseTest {

    private val db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()

    @After fun close() = db.close()

    @Test fun `a fresh database has all seven tables`() {
        val tables = mutableSetOf<String>()
        db.openHelper.readableDatabase.query("SELECT name FROM sqlite_master WHERE type = 'table'").use {
            while (it.moveToNext()) tables += it.getString(0)
        }
        assertTrue(
            tables.toString(),
            tables.containsAll(listOf("goal", "goal_target", "goal_name", "goal_count", "reason", "day_reason", "day_note")),
        )
    }

    @Test fun `dates are stored as ISO text and read back equal`() = runTest {
        val start = LocalDate.parse("2026-12-10")
        db.goalDao().insertGoal(GoalEntity(type = PracticeType.NIANJING, startDate = start))

        assertEquals(start, db.goalDao().goals().first().single().startDate)
        db.openHelper.readableDatabase.query("SELECT startDate FROM goal").use {
            it.moveToFirst()
            assertEquals("2026-12-10", it.getString(0))
        }
    }

    @Test fun `practice types are stored as their codes and read back equal`() = runTest {
        PracticeType.entries.forEach {
            db.goalDao().insertGoal(GoalEntity(type = it, startDate = LocalDate.parse("2026-12-10")))
        }

        assertEquals(PracticeType.entries, db.goalDao().goals().first().map { it.type })
        val codes = mutableListOf<String>()
        db.openHelper.readableDatabase.query("SELECT practiceType FROM goal ORDER BY id").use {
            while (it.moveToNext()) codes += it.getString(0)
        }
        assertEquals(PracticeType.entries.map { it.code }, codes)
    }

    @get:Rule val migrations = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test fun `version 1 to 2 keeps every goal and orders them as they were added`() {
        migrations.createDatabase(MIGRATION_DB, 1).use {
            it.execSQL(
                "INSERT INTO goal (id, practiceType, name, startDate, deletedDate) VALUES " +
                    "(1, 'nianjing', '大悲咒', '2026-12-01', NULL), (4, 'nianjing', '心经', '2026-12-02', '2026-12-05')",
            )
            it.execSQL("INSERT INTO goal_target (goalId, effectiveFrom, target) VALUES (1, '2026-12-01', 21)")
            it.execSQL("INSERT INTO goal_count (goalId, date, count) VALUES (1, '2026-12-03', 7)")
        }

        val migrated = migrations.runMigrationsAndValidate(MIGRATION_DB, 2, true, MIGRATION_1_2)

        val rows = mutableListOf<String>()
        migrated.query("SELECT id, name, deletedDate, sortOrder FROM goal ORDER BY id").use {
            while (it.moveToNext()) rows += "${it.getLong(0)} ${it.getString(1)} ${it.getString(2)} ${it.getInt(3)}"
        }
        assertEquals(listOf("1 大悲咒 null 1", "4 心经 2026-12-05 4"), rows)
        migrated.query("SELECT count FROM goal_count WHERE goalId = 1").use {
            it.moveToFirst()
            assertEquals(7, it.getInt(0))
        }
    }

    @Test fun `version 2 to 3 gives each goal its name from its start date and keeps everything else`() {
        migrations.createDatabase(MIGRATION_DB, 2).use {
            it.execSQL(
                "INSERT INTO goal (id, practiceType, name, startDate, deletedDate, sortOrder) VALUES " +
                    "(1, 'nianjing', '大悲咒', '2026-12-01', NULL, 2), (4, 'baihua', '白话佛法', '2026-12-02', '2026-12-05', 1)",
            )
            it.execSQL("INSERT INTO goal_target (goalId, effectiveFrom, target) VALUES (1, '2026-12-01', 21), (1, '2026-12-08', 30)")
            it.execSQL("INSERT INTO goal_count (goalId, date, count) VALUES (1, '2026-12-03', 7), (4, '2026-12-04', 1)")
        }

        val migrated = migrations.runMigrationsAndValidate(MIGRATION_DB, 3, true, MIGRATION_2_3)

        fun rows(sql: String) = mutableListOf<String>().also { out ->
            migrated.query(sql).use { c ->
                while (c.moveToNext()) out += (0 until c.columnCount).joinToString(" ") { "${c.getString(it)}" }
            }
        }
        assertEquals(
            listOf("1 nianjing 2026-12-01 null 2", "4 baihua 2026-12-02 2026-12-05 1"),
            rows("SELECT id, practiceType, startDate, deletedDate, sortOrder FROM goal ORDER BY id"),
        )
        assertEquals(
            listOf("1 2026-12-01 大悲咒", "4 2026-12-02 白话佛法"),
            rows("SELECT goalId, effectiveFrom, name FROM goal_name ORDER BY goalId"),
        )
        assertEquals(listOf("1 2026-12-01 21", "1 2026-12-08 30"), rows("SELECT * FROM goal_target ORDER BY effectiveFrom"))
        assertEquals(listOf("1 2026-12-03 7", "4 2026-12-04 1"), rows("SELECT * FROM goal_count ORDER BY goalId"))
    }

    @Test fun `a goal added after migrating gets the next id`() {
        migrations.createDatabase(MIGRATION_DB, 2).use {
            it.execSQL("INSERT INTO goal (id, practiceType, name, startDate, sortOrder) VALUES (7, 'nianjing', '大悲咒', '2026-12-01', 1)")
        }
        val migrated = migrations.runMigrationsAndValidate(MIGRATION_DB, 3, true, MIGRATION_2_3)

        migrated.execSQL("INSERT INTO goal (practiceType, startDate) VALUES ('nianjing', '2026-12-10')")
        migrated.query("SELECT MAX(id) FROM goal").use {
            it.moveToFirst()
            assertEquals(8, it.getInt(0))
        }
    }

    @Test fun `the app opens a version 2 file with its goals, names, targets and counts intact`() = runTest {
        migrations.createDatabase(MIGRATION_DB, 2).use {
            it.execSQL("INSERT INTO goal (id, practiceType, name, startDate, sortOrder) VALUES (1, 'nianjing', '大悲咒', '2026-12-01', 1)")
            it.execSQL("INSERT INTO goal_target (goalId, effectiveFrom, target) VALUES (1, '2026-12-01', 21)")
            it.execSQL("INSERT INTO goal_count (goalId, date, count) VALUES (1, '2026-12-03', 7)")
        }
        val app = RuntimeEnvironment.getApplication()
        val opened = PracticeDatabase.open(app, MIGRATION_DB).room

        try {
            val days = DaysRepository(opened, fixedToday()).day(date("12-03")).first()
            val goal = days.groups.single().goals.single()
            assertEquals(listOf("大悲咒", "21", "7"), listOf(goal.name, "${goal.target}", "${goal.count}"))
        } finally {
            opened.close()
        }
    }

    @Test fun `the first schema is exported for future migrations`() {
        val schema = File("schemas/dev.practicejournal.core.database.AppDatabase/1.json")
        assertTrue("missing ${schema.absolutePath}", schema.exists())
    }
}
