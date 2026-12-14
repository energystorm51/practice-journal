package dev.practicejournal.core

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodayTest {

    private val adelaide = ZoneId.of("Australia/Adelaide")

    private fun at(text: String) = LocalDateTime.parse(text).atZone(adelaide)

    @Test
    fun `emits today's date`() = runTest {
        val clock = SettableClock(at("2026-12-10T09:00"))

        assertEquals(LocalDate.parse("2026-12-10"), today(clock).first())
    }

    @Test
    fun `time to midnight from just before it`() {
        assertEquals(Duration.ofSeconds(30), timeUntilNextMidnight(at("2026-12-10T23:59:30")))
    }

    @Test
    fun `at exactly midnight the next midnight is a day away`() {
        assertEquals(Duration.ofHours(24), timeUntilNextMidnight(at("2026-12-11T00:00")))
    }

    @Test
    fun `a day when clocks go forward is 23 hours`() {
        assertEquals(Duration.ofHours(23), timeUntilNextMidnight(at("2026-10-04T00:00")))
    }

    @Test
    fun `a day when clocks go back is 25 hours`() {
        assertEquals(Duration.ofHours(25), timeUntilNextMidnight(at("2027-04-04T00:00")))
    }

    @Test
    fun `emits the new date after midnight`() = runTest {
        val clock = SettableClock(at("2026-12-10T23:59:30"))
        val dates = mutableListOf<LocalDate>()
        val job = launch { today(clock).toList(dates) }

        runCurrent()
        clock.now = at("2026-12-11T00:00").toInstant()
        advanceTimeBy(30_000)
        runCurrent()
        job.cancel()

        assertEquals(listOf(LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-11")), dates)
    }

    @Test
    fun `a time change moves to the new date at once`() = runTest {
        val clock = SettableClock(at("2026-12-10T09:00"))
        val changes = MutableSharedFlow<Unit>()
        val dates = mutableListOf<LocalDate>()
        val job = launch { today(clock, changes).toList(dates) }

        runCurrent()
        clock.now = at("2026-12-12T09:00").toInstant()
        changes.emit(Unit)
        runCurrent()
        job.cancel()

        assertEquals(listOf(LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-12")), dates)
    }

    @Test
    fun `a time change on the same date emits nothing new`() = runTest {
        val clock = SettableClock(at("2026-12-10T09:00"))
        val changes = MutableSharedFlow<Unit>()
        val dates = mutableListOf<LocalDate>()
        val job = launch { today(clock, changes).toList(dates) }

        runCurrent()
        clock.now = at("2026-12-10T15:00").toInstant()
        changes.emit(Unit)
        runCurrent()
        job.cancel()

        assertEquals(listOf(LocalDate.parse("2026-12-10")), dates)
    }

    @Test
    fun `after a time change midnight is worked out again`() = runTest {
        val clock = SettableClock(at("2026-12-10T09:00"))
        val changes = MutableSharedFlow<Unit>()
        val dates = mutableListOf<LocalDate>()
        val job = launch { today(clock, changes).toList(dates) }

        runCurrent()
        // The phone's time is set to 23:59 the same day: midnight is now a minute away, not 15 hours.
        clock.now = at("2026-12-10T23:59").toInstant()
        changes.emit(Unit)
        runCurrent()
        clock.now = at("2026-12-11T00:00").toInstant()
        advanceTimeBy(60_000)
        runCurrent()
        job.cancel()

        assertEquals(listOf(LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-11")), dates)
    }

    /** A clock in Adelaide's timezone that a test can move by hand. */
    private class SettableClock(start: java.time.ZonedDateTime) : Clock() {
        var now: Instant = start.toInstant()
        private val zone = start.zone
        override fun getZone(): ZoneId = zone
        override fun withZone(zone: ZoneId): Clock = this
        override fun instant(): Instant = now
    }
}
