package dev.practicejournal.components

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import dev.practicejournal.R
import java.time.LocalDate
import java.time.YearMonth

/** 12月4日（星期五）: every full date is written with its weekday (spec §4). */
fun Resources.dateWithWeekday(date: LocalDate): String {
    val weekday = getStringArray(R.array.common_weekdays)[date.dayOfWeek.value - 1]
    return getString(R.string.common_date_with_weekday, date.monthValue, date.dayOfMonth, weekday)
}

/** 2026年12月 */
fun Resources.monthTitle(month: YearMonth): String =
    getString(R.string.common_month_title, month.year, month.monthValue)

@Composable
fun dateWithWeekday(date: LocalDate): String {
    LocalConfiguration.current // read so the text follows a language change
    return LocalContext.current.resources.dateWithWeekday(date)
}

@Composable
fun monthTitle(month: YearMonth): String {
    LocalConfiguration.current
    return LocalContext.current.resources.monthTitle(month)
}
