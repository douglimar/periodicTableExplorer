package br.com.ddmsoftware.periodictableexplorer.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val quizTimerEnabled: Boolean = true,
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    val preferences: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            quizTimerEnabled = prefs[QUIZ_TIMER] ?: true,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    suspend fun setQuizTimerEnabled(enabled: Boolean) {
        dataStore.edit { it[QUIZ_TIMER] = enabled }
    }

    /** Volta às configurações padrão (usado em "Apagar meus dados"). */
    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val QUIZ_TIMER = booleanPreferencesKey("quiz_timer_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
