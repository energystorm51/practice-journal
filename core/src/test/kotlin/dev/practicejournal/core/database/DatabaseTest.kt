package dev.practicejournal.core.database

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import dev.practicejournal.core.goals.data.GoalEntity
import dev.practicejournal.core.goals.model.PracticeType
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

    @Test fun `a fresh database has all six tables`() {
        val tables = mutableSetOf<String>()
        db.openHelper.readableDatabase.query("SELECT name FROM sqlite_master WHERE type = 'table'").use {
            while (it.moveToNext()) tables += it.getString(0)
        }
        assertTrue(
            tables.toString(),
            tables.containsAll(listOf("goal", "goal_target", "goal_count", "reason", "day_reason", "day_note")),
        )
    }

    @Test fun `dates are stored as ISO text and read back equal`() = runTest {
        val start = LocalDate.parse("2026-12-10")
        db.goalDao().insertGoal(GoalEntity(type = PracticeType.NIANJING, name = "大悲咒", startDate = start))

        assertEquals(start, db.goalDao().goals().first().single().startDate)
        db.openHelper.readableDatabase.query("SELECT startDate FROM goal").use {
            it.moveToFirst()
            assertEquals("2026-12-10", it.getString(0))
        }
    }

    @Test fun `practice types are stored as their codes and read back equal`() = runTest {
        PracticeType.entries.forEach {
            db.goalDao().insertGoal(GoalEntity(type = it, name = it.code, startDate = LocalDate.parse("2026-12-10")))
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

    @Test fun `the first schema is exported for future migrations`() {
        val schema = File("schemas/dev.practicejournal.core.database.AppDatabase/1.json")
        assertTrue("missing ${schema.absolutePath}", schema.exists())
    }
}
