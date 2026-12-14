package dev.practicejournal.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.practicejournal.PracticeJournalApp
import dev.practicejournal.core.settings.SettingsRepository
import dev.practicejournal.core.settings.model.ThemeChoice
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Everything 设置 draws (spec §4.5). */
data class SettingsUiState(
    val loading: Boolean = true,
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
)

class SettingsViewModel(private val settings: SettingsRepository) : ViewModel() {

    val state: StateFlow<SettingsUiState> =
        settings.settings
            .map { SettingsUiState(loading = false, theme = it.theme) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    /** The app applies the choice itself as soon as it's saved (see PracticeJournalApp). */
    fun onTheme(choice: ThemeChoice) {
        viewModelScope.launch { settings.setTheme(choice) }
    }

    val actions = SettingsActions(onTheme = ::onTheme)

    companion object {
        val Factory = viewModelFactory {
            initializer { SettingsViewModel((this[APPLICATION_KEY] as PracticeJournalApp).container.settings) }
        }
    }
}
