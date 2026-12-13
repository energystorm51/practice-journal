package dev.practicejournal.core.database

import androidx.room.Room
import dev.practicejournal.core.goals.data.GoalEntity
import dev.practicejournal.core.goals.model.PracticeType
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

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

    @Test fun `the first schema is exported for future migrations`() {
        val schema = File("schemas/dev.practicejournal.core.database.AppDatabase/1.json")
        assertTrue("missing ${schema.absolutePath}", schema.exists())
    }
}
