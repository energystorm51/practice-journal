package dev.practicejournal.core.reminders.rules

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderRulesTest {

    private val adelaide = ZoneId.of("Australia/Adelaide")
    private val eight = LocalTime.of(8, 0)

    private fun at(text: String): ZonedDateTime = LocalDateTime.parse(text).atZone(adelaide)
    private fun times(vararg text: String) = text.map(LocalTime::parse)

    @Test
    fun `default settings ring four times`() {
        assertEquals(times("08:00", "12:00", "16:00", "20:00"), reminderTimes(eight, 4))
    }

    @Test
    fun `an uneven interval stops before midnight`() {
        assertEquals(times("08:00", "13:00", "18:00", "23:00"), reminderTimes(eight, 5))
    }

    @Test
    fun `a late first time rings once`() {
        assertEquals(times("22:30"), reminderTimes(LocalTime.of(22, 30), 4))
    }

    @Test
    fun `a midnight start`() {
        assertEquals(times("00:00", "12:00"), reminderTimes(LocalTime.MIDNIGHT, 12))
    }

    @Test
    fun `every hour from eight`() {
        val result = reminderTimes(eight, 1)
        assertEquals(16, result.size)
        assertEquals(LocalTime.of(23, 0), result.last())
    }

    @Test
    fun `before the first time`() {
        assertEquals(at("2026-12-14T08:00"), nextReminder(at("2026-12-14T07:00"), eight, 4, todayOpen = true))
    }

    @Test
    fun `exactly on a time rings at the next one`() {
        assertEquals(at("2026-12-14T12:00"), nextReminder(at("2026-12-14T08:00"), eight, 4, todayOpen = true))
    }

    @Test
    fun `between times`() {
        assertEquals(at("2026-12-14T16:00"), nextReminder(at("2026-12-14T13:10"), eight, 4, todayOpen = true))
    }

    @Test
    fun `after the last time it's tomorrow's first`() {
        assertEquals(at("2026-12-15T08:00"), nextReminder(at("2026-12-14T21:00"), eight, 4, todayOpen = true))
    }

    @Test
    fun `a complete day waits for tomorrow`() {
        assertEquals(at("2026-12-15T08:00"), nextReminder(at("2026-12-14T13:10"), eight, 4, todayOpen = false))
    }

    @Test
    fun `a time the clocks skip rings just after the jump`() {
        // Adelaide jumps from 02:00 to 03:00 on 2026-10-04.
        val result = nextReminder(at("2026-10-04T01:00"), LocalTime.of(2, 30), 4, todayOpen = true)
        assertEquals(LocalDateTime.parse("2026-10-04T03:30"), result.toLocalDateTime())
    }

    @Test
    fun `a time the clocks repeat rings once, the first time`() {
        // Adelaide goes back from 03:00 to 02:00 on 2027-04-04.
        val first = nextReminder(at("2027-04-04T01:00"), LocalTime.of(2, 30), 4, todayOpen = true)
        val repeated = LocalDateTime.parse("2027-04-04T02:30").atZone(adelaide).withEarlierOffsetAtOverlap()
        assertEquals(repeated, first)
        assertEquals(LocalDateTime.parse("2027-04-04T06:30"), nextReminder(first, LocalTime.of(2, 30), 4, true).toLocalDateTime())
    }

    @Test
    fun `across the new year`() {
        assertEquals(at("2027-01-01T08:00"), nextReminder(at("2026-12-31T21:00"), eight, 4, todayOpen = true))
    }
}
