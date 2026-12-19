package dev.practicejournal.weekly

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.practicejournal.R
import dev.practicejournal.components.ComingSoon

@Composable
fun WeeklyListScreen(modifier: Modifier = Modifier) {
    ComingSoon(title = R.string.weekly_title, modifier = modifier)
}
