package dev.practicejournal.ui.goals

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.practicejournal.R
import dev.practicejournal.ui.components.ComingSoon

/** 功课, goal management (spec §4.4). It gets its ViewModel when it gets content, in Stage 1. */
@Composable
fun GoalsScreen(modifier: Modifier = Modifier) {
    ComingSoon(title = R.string.goals_title, modifier = modifier)
}
