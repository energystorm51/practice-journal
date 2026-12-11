package dev.practicejournal.ui.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.practicejournal.R
import dev.practicejournal.ui.components.ComingSoon

/** 日历, the home screen (spec §4.1). It gets its ViewModel when it gets content, in Stage 1. */
@Composable
fun CalendarScreen(modifier: Modifier = Modifier) {
    ComingSoon(title = R.string.calendar_title, modifier = modifier)
}
