package br.com.ddmsoftware.periodictableexplorer.presentation.screens.settings

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.ddmsoftware.periodictableexplorer.ads.manager.AdsManager
import br.com.ddmsoftware.periodictableexplorer.data.preferences.ThemeMode
import br.com.ddmsoftware.periodictableexplorer.data.preferences.UserPreferencesRepository
import br.com.ddmsoftware.periodictableexplorer.domain.usecase.DeleteUserDataUseCase
import br.com.ddmsoftware.periodictableexplorer.domain.usecase.ObserveDataVersionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dataVersion: Int = 0,
    val quizTimerEnabled: Boolean = true,
    val adsEnabledInBuild: Boolean = false,
    val privacyOptionsRequired: Boolean = false,
)

enum class SettingsEvent { DATA_DELETED, NO_AD_PREFERENCES }

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: UserPreferencesRepository,
    observeDataVersion: ObserveDataVersionUseCase,
    private val ads: AdsManager,
    private val deleteUserData: DeleteUserDataUseCase,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        combine(preferences.preferences, observeDataVersion(), ads.privacyOptionsRequired) { prefs, version, optionsRequired ->
            SettingsUiState(
                themeMode = prefs.themeMode,
                dataVersion = version,
                quizTimerEnabled = prefs.quizTimerEnabled,
                adsEnabledInBuild = ads.config.enabled,
                privacyOptionsRequired = optionsRequired,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    private val _events = MutableSharedFlow<SettingsEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<SettingsEvent> = _events.asSharedFlow()

    fun setQuizTimerEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setQuizTimerEnabled(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    /** "Privacidade e preferências de anúncios": abre o formulário do UMP quando a região tem um. */
    fun openAdPrivacyOptions(activity: Activity?) {
        if (activity != null && uiState.value.privacyOptionsRequired) {
            ads.showPrivacyOptions(activity) {}
        } else {
            _events.tryEmit(SettingsEvent.NO_AD_PREFERENCES)
        }
    }

    /** Apaga favoritos, partidas, estatísticas, preferências e as escolhas de consentimento. */
    fun deleteAllData(activity: Activity?) {
        viewModelScope.launch {
            deleteUserData()
            if (activity != null) ads.resetConsent(activity)
            _events.tryEmit(SettingsEvent.DATA_DELETED)
        }
    }
}
