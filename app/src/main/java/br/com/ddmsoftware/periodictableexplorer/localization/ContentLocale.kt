package br.com.ddmsoftware.periodictableexplorer.localization

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.ConfigurationCompat
import java.util.Locale

/** Locale atual da interface (o que o usuário escolheu ou o do sistema). */
@Composable
fun currentUiLocale(): Locale =
    ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()

/** Etiqueta do conteúdo (assets/elements/i18n) correspondente ao idioma atual. */
@Composable
fun currentContentLocaleTag(): String = AppLocales.resolve(currentUiLocale())
