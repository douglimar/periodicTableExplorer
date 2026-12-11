package br.com.ddmsoftware.periodictableexplorer.presentation.screens.privacy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.ddmsoftware.periodictableexplorer.BuildConfig
import br.com.ddmsoftware.periodictableexplorer.R

/** Política de privacidade dentro do app, traduzida e disponível sem internet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    val sections = listOf(
        R.string.privacy_data_title to R.string.privacy_data_text,
        R.string.privacy_ads_title to R.string.privacy_ads_text,
        R.string.privacy_children_title to R.string.privacy_children_text,
        R.string.privacy_sdks_title to R.string.privacy_sdks_text,
        R.string.privacy_choices_title to R.string.privacy_choices_text,
        R.string.privacy_delete_title to R.string.privacy_delete_text,
        R.string.privacy_contact_title to R.string.privacy_contact_text,
    )
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.privacy_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.detail_back))
                }
            },
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("privacy_policy"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.privacy_intro), style = MaterialTheme.typography.bodyLarge)
            sections.forEach { (title, text) ->
                Text(
                    stringResource(title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 12.dp).semantics { heading() },
                )
                Text(stringResource(text))
            }
            if (BuildConfig.PRIVACY_CONTACT.isNotBlank()) {
                Text(BuildConfig.PRIVACY_CONTACT, style = MaterialTheme.typography.bodyLarge)
            }
            if (BuildConfig.PRIVACY_POLICY_URL.isNotBlank()) {
                Text(
                    stringResource(R.string.privacy_online_version, BuildConfig.PRIVACY_POLICY_URL),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                stringResource(R.string.privacy_updated),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
