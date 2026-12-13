package dev.practicejournal.calendar

import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

/** The month grid starts on Monday (spec §4.1). */
class MonthGridTest {

    @Test fun `December 2026 starts on a Tuesday`() = assertEquals(1, leadingBlanks(YearMonth.of(2026, 12)))

    @Test fun `November 2026 starts on a Sunday`() = assertEquals(6, leadingBlanks(YearMonth.of(2026, 11)))

    @Test fun `February 2027 starts on a Monday`() = assertEquals(0, leadingBlanks(YearMonth.of(2027, 2)))

    @Test fun `weeks fill whole rows`() {
        assertEquals(5, weekRows(YearMonth.of(2026, 12)))
        assertEquals(6, weekRows(YearMonth.of(2026, 11)))
        assertEquals(4, weekRows(YearMonth.of(2027, 2)))
    }
}
