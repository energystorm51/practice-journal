package dev.practicejournal.weekly

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.practicejournal.R
import dev.practicejournal.components.ComingSoon

/** 周报, the list of weeks (spec §4.3). It gets its ViewModel when it gets content, in Stage 4. */
@Composable
fun WeeklyListScreen(modifier: Modifier = Modifier) {
    ComingSoon(title = R.string.weekly_title, modifier = modifier)
}
