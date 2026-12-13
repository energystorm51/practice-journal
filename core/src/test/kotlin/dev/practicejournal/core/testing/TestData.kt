package dev.practicejournal.core.testing

import androidx.room.Room
import dev.practicejournal.core.database.AppDatabase
import dev.practicejournal.core.today
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import org.robolectric.RuntimeEnvironment

internal val adelaide: ZoneId = ZoneId.of("Australia/Adelaide")

/** The fixed "now" for repository tests: Thursday 2026-12-10, 09:00 in Adelaide. */
internal fun fixedToday(at: String = "2026-12-10T09:00"): Flow<LocalDate> =
    today(Clock.fixed(LocalDateTime.parse(at).atZone(adelaide).toInstant(), adelaide))

internal fun inMemoryDatabase(): AppDatabase =
    Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()

internal fun date(text: String): LocalDate = LocalDate.parse("2026-$text")

/** A clock a test can move by hand. */
internal class SettableClock(start: String) : Clock() {
    var now: Instant = LocalDateTime.parse(start).atZone(adelaide).toInstant()
    override fun getZone(): ZoneId = adelaide
    override fun withZone(zone: ZoneId): Clock = this
    override fun instant(): Instant = now
}
