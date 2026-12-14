package dev.practicejournal.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.practicejournal.PracticeJournalApp
import dev.practicejournal.core.reminders.RemindersRepository
import dev.practicejournal.core.settings.SettingsRepository
import dev.practicejournal.core.settings.model.Settings
import dev.practicejournal.core.settings.model.ThemeChoice
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Everything 设置 draws (spec §4.5). */
data class SettingsUiState(
    val loading: Boolean = true,
    val remindersOn: Boolean = true,
    val firstReminder: LocalTime = LocalTime.of(8, 0),
    val intervalHours: Int = 4,
    /** The day's reminder times with these settings, for the line under the interval. */
    val todaysTimes: List<LocalTime> = emptyList(),
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    /** The time-picker dialog is open. */
    val pickingTime: Boolean = false,
    /** 每日提醒 is on but Android is blocking the reminders: show the banner. */
    val notificationsBlocked: Boolean = false,
)

internal fun settingsUiState(
    s: Settings,
    todaysTimes: List<LocalTime>,
    picking: Boolean,
    notificationsAllowed: Boolean,
) = SettingsUiState(
    loading = false,
    remindersOn = s.remindersOn,
    firstReminder = s.firstReminder,
    intervalHours = s.intervalHours,
    todaysTimes = todaysTimes,
    theme = s.theme,
    pickingTime = picking,
    notificationsBlocked = s.remindersOn && !notificationsAllowed,
)

class SettingsViewModel(
    private val settings: SettingsRepository,
    private val reminders: RemindersRepository,
) : ViewModel() {

    private val pickingTime = MutableStateFlow(false)

    /** Checked by the screen each time 设置 comes back into view, since the fix happens elsewhere. */
    private val notificationsAllowed = MutableStateFlow(true)

    val state: StateFlow<SettingsUiState> =
        combine(settings.settings, pickingTime, notificationsAllowed) { s, picking, allowed ->
            settingsUiState(s, reminders.timesOfDay(s.firstReminder, s.intervalHours), picking, allowed)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    /** The app re-arms the alarm and applies the theme itself as soon as a setting is saved. */
    private fun save(block: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settings.block() }
    }

    fun onNotificationsChecked(allowed: Boolean) {
        notificationsAllowed.value = allowed
    }

    val actions = SettingsActions(
        onTheme = { save { setTheme(it) } },
        onRemindersOn = { save { setRemindersOn(it) } },
        onPickTime = { pickingTime.value = true },
        onTimePicked = {
            pickingTime.value = false
            save { setFirstReminder(it) }
        },
        onTimeDismiss = { pickingTime.value = false },
        // The repository refuses anything outside 1–12 hours, so these can't overshoot.
        onIntervalDown = { save { setIntervalHours(state.value.intervalHours - 1) } },
        onIntervalUp = { save { setIntervalHours(state.value.intervalHours + 1) } },
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as PracticeJournalApp).container
                SettingsViewModel(container.settings, container.reminders)
            }
        }
    }
}
