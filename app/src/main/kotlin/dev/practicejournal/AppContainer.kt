package dev.practicejournal

import android.content.Context
import dev.practicejournal.core.database.PracticeDatabase
import dev.practicejournal.core.days.DaysRepository
import dev.practicejournal.core.goals.GoalsRepository
import dev.practicejournal.core.today
import java.time.Clock

/**
 * Creates the database and the repositories, nothing else. Hand-written instead of a
 * dependency-injection library (spec §5); ViewModel factories read from it.
 */
class AppContainer(context: Context) {
    private val database = PracticeDatabase.open(context)
    private val today = today(Clock.systemDefaultZone())

    val goals = GoalsRepository(database, today)
    val days = DaysRepository(database, today)
}
