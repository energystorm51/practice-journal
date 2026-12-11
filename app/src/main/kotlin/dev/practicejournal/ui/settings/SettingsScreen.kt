package dev.practicejournal.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.practicejournal.R
import dev.practicejournal.ui.components.ComingSoon

/** 设置 (spec §4.5). It gets its ViewModel when it gets content, in Stage 2. */
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    ComingSoon(title = R.string.settings_title, modifier = modifier)
}
