package dev.practicejournal.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.practicejournal.R

/** The four bottom tabs, in order (spec §4). A route is an internal id, never shown. */
enum class Tab(
    val route: String,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
) {
    Calendar("calendar", R.string.calendar_title, R.drawable.ic_tab_calendar),
    Weekly("weekly", R.string.weekly_title, R.drawable.ic_tab_weekly),
    Goals("goals", R.string.goals_title, R.drawable.ic_tab_goals),
    Settings("settings", R.string.settings_title, R.drawable.ic_tab_settings),
}
