package dev.practicejournal.components

import dev.practicejournal.R
import dev.practicejournal.core.goals.model.PracticeType
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class DateTextTest {

    private val resources = RuntimeEnvironment.getApplication().resources

    @Test fun `a full date has its weekday`() =
        assertEquals("12月6日（星期日）", resources.dateWithWeekday(LocalDate.parse("2026-12-06")))

    @Test fun `another weekday`() =
        assertEquals("12月4日（星期五）", resources.dateWithWeekday(LocalDate.parse("2026-12-04")))

    @Test fun `a Monday`() =
        assertEquals("12月7日（星期一）", resources.dateWithWeekday(LocalDate.parse("2026-12-07")))

    @Test fun `the month title`() = assertEquals("2026年12月", resources.monthTitle(YearMonth.of(2026, 12)))

    @Test fun `every practice type has a name and a unit`() {
        val names = PracticeType.entries.map { resources.getString(it.nameRes) to resources.getString(it.unitRes) }
        assertEquals(listOf("念经" to "遍", "小房子" to "张", "白话佛法" to "篇"), names)
    }

    @Test fun `the app name still resolves`() = assertEquals("功课本", resources.getString(R.string.common_app_name))
}
