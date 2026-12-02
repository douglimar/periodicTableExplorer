package com.periodicexplorer.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.periodicexplorer.data.preferences.ThemeMode
import com.periodicexplorer.data.preferences.UserPreferencesRepository
import com.periodicexplorer.domain.usecase.ObserveDataVersionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dataVersion: Int = 0,
    val quizTimerEnabled: Boolean = true,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: UserPreferencesRepository,
    observeDataVersion: ObserveDataVersionUseCase,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        combine(preferences.preferences, observeDataVersion()) { prefs, version ->
            SettingsUiState(themeMode = prefs.themeMode, dataVersion = version, quizTimerEnabled = prefs.quizTimerEnabled)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setQuizTimerEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setQuizTimerEnabled(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }
}
