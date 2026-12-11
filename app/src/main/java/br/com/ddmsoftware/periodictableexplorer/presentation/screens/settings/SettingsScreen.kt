package br.com.ddmsoftware.periodictableexplorer.presentation.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import br.com.ddmsoftware.periodictableexplorer.presentation.components.findActivity
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.ddmsoftware.periodictableexplorer.BuildConfig
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.data.preferences.ThemeMode
import br.com.ddmsoftware.periodictableexplorer.localization.AppLocales
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

@Composable
fun SettingsScreen(onOpenPrivacyPolicy: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalContext.current.findActivity()
    var confirmDelete by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            info = when (event) {
                SettingsEvent.DATA_DELETED -> R.string.settings_delete_done
                SettingsEvent.NO_AD_PREFERENCES -> R.string.settings_ad_privacy_none
            }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.settings_delete_data)) },
            text = { Text(stringResource(R.string.settings_delete_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        viewModel.deleteAllData(activity)
                    },
                    modifier = Modifier.testTag("delete_confirm"),
                ) { Text(stringResource(R.string.settings_delete_action)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.settings_cancel)) }
            },
        )
    }
    info?.let { message ->
        AlertDialog(
            onDismissRequest = { info = null },
            text = { Text(stringResource(message)) },
            confirmButton = { TextButton(onClick = { info = null }) { Text(stringResource(R.string.settings_ok)) } },
        )
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)

        SectionTitle(stringResource(R.string.settings_language))
        LanguagePicker()

        SectionTitle(stringResource(R.string.settings_appearance))
        Column(Modifier.selectableGroup()) {
            ThemeOption(ThemeMode.SYSTEM, R.string.settings_theme_system, state.themeMode, viewModel::setThemeMode)
            ThemeOption(ThemeMode.LIGHT, R.string.settings_theme_light, state.themeMode, viewModel::setThemeMode)
            ThemeOption(ThemeMode.DARK, R.string.settings_theme_dark, state.themeMode, viewModel::setThemeMode)
        }

        SectionTitle(stringResource(R.string.settings_quiz))
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .toggleable(
                    value = state.quizTimerEnabled,
                    onValueChange = viewModel::setQuizTimerEnabled,
                    role = Role.Switch,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.settings_timer))
                Text(
                    stringResource(R.string.settings_timer_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.quizTimerEnabled, onCheckedChange = null, modifier = Modifier.testTag("timer_switch"))
        }

        SectionTitle(stringResource(R.string.settings_privacy))
        Text(
            stringResource(if (state.adsEnabledInBuild) R.string.settings_ads_info else R.string.settings_ads_off),
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedButton(
            onClick = onOpenPrivacyPolicy,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("privacy_policy_button"),
        ) { Text(stringResource(R.string.privacy_title)) }
        OutlinedButton(
            onClick = { viewModel.openAdPrivacyOptions(activity) },
            modifier = Modifier.fillMaxWidth().testTag("ad_privacy_button"),
        ) { Text(stringResource(R.string.settings_ad_privacy)) }
        OutlinedButton(
            onClick = { confirmDelete = true },
            modifier = Modifier.fillMaxWidth().testTag("delete_data_button"),
        ) { Text(stringResource(R.string.settings_delete_data)) }

        SectionTitle(stringResource(R.string.settings_about))
        Text(stringResource(R.string.settings_version, BuildConfig.VERSION_NAME))
        Text(stringResource(R.string.settings_data_version, state.dataVersion))
        Text(stringResource(R.string.settings_offline_note), modifier = Modifier.padding(top = 8.dp))

        SectionTitle(stringResource(R.string.settings_sources))
        Text(stringResource(R.string.settings_sources_text))
        listOf(
            "IUPAC CIAAW" to "https://www.ciaaw.org/abridged-atomic-weights.htm",
            "NIST Atomic Spectra Database" to "https://physics.nist.gov/PhysRefData/ASD/ionEnergy.html",
            "PubChem Periodic Table" to "https://pubchem.ncbi.nlm.nih.gov/periodic-table/",
        ).forEach { (name, url) ->
            Text(
                "$name — $url",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
    )
}

/** Idioma do app via AppCompat (salvo pelo sistema; no Android 13+ também aparece nas configurações do aparelho). */
@Composable
private fun LanguagePicker() {
    val current = AppCompatDelegate.getApplicationLocales().takeIf { !it.isEmpty }?.get(0)
    val selectedTag = current?.let { AppLocales.resolve(it) }
    Column(Modifier.selectableGroup()) {
        LanguageOption(stringResource(R.string.settings_language_system), selectedTag == null, "language_system") {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
        }
        AppLocales.LANGUAGES.forEach { language ->
            LanguageOption(language.nativeName, selectedTag == language.tag, "language_${language.tag}") {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
            }
        }
    }
}

@Composable
private fun LanguageOption(label: String, selected: Boolean, tag: String, onSelect: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = selected, onClick = { if (!selected) onSelect() }, role = Role.RadioButton)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, modifier = Modifier.padding(start = 12.dp))
    }
}

@Composable
private fun ThemeOption(mode: ThemeMode, label: Int, selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = mode == selected, onClick = { onSelect(mode) }, role = Role.RadioButton),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = mode == selected, onClick = null)
        Text(stringResource(label), modifier = Modifier.padding(start = 12.dp))
    }
}
