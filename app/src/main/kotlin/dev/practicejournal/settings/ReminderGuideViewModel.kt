package dev.practicejournal.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.practicejournal.PracticeJournalApp
import dev.practicejournal.core.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReminderGuideUiState(val show: Boolean = false, val notificationsAllowed: Boolean = false)

class ReminderGuideViewModel(private val settings: SettingsRepository) : ViewModel() {

    private val notificationsAllowed = MutableStateFlow(false)

    val state: StateFlow<ReminderGuideUiState> =
        combine(settings.settings, notificationsAllowed) { s, allowed ->
            ReminderGuideUiState(show = !s.guideSeen, notificationsAllowed = allowed)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReminderGuideUiState())

    fun onNotificationsChecked(allowed: Boolean) {
        notificationsAllowed.value = allowed
    }

    /** 完成, or a swipe away: either way it isn't shown again. */
    fun onDone() {
        viewModelScope.launch { settings.markGuideSeen() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ReminderGuideViewModel((this[APPLICATION_KEY] as PracticeJournalApp).container.settings) }
        }
    }
}
