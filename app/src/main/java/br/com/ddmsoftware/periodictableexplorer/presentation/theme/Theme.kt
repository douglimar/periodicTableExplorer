package br.com.ddmsoftware.periodictableexplorer.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import br.com.ddmsoftware.periodictableexplorer.data.preferences.ThemeMode

private val LightColors = lightColorScheme(
    primary = Teal40,
    onPrimary = Neutral99,
    primaryContainer = Teal90,
    onPrimaryContainer = Teal10,
    secondary = Amber40,
    secondaryContainer = Amber90,
    background = Neutral99,
    surface = Neutral99,
    surfaceVariant = Neutral95,
)

private val DarkColors = darkColorScheme(
    primary = Teal80,
    onPrimary = Teal20,
    primaryContainer = Teal20,
    onPrimaryContainer = Teal90,
    secondary = Amber80,
    background = Neutral10,
    surface = Neutral10,
    surfaceVariant = Neutral20,
    onSurface = Neutral90,
)

/** Indica às telas se o tema efetivo é escuro (para as cores das categorias). */
val LocalDarkTheme = staticCompositionLocalOf { false }

@Composable
fun PeriodicTableExplorerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    CompositionLocalProvider(LocalDarkTheme provides dark) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = AppTypography,
            content = content,
        )
    }
}
