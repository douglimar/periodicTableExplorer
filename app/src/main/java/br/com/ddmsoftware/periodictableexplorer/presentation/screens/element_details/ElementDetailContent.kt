package br.com.ddmsoftware.periodictableexplorer.presentation.screens.element_details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import br.com.ddmsoftware.periodictableexplorer.localization.currentUiLocale
import br.com.ddmsoftware.periodictableexplorer.presentation.components.labelRes
import br.com.ddmsoftware.periodictableexplorer.presentation.theme.LocalDarkTheme
import br.com.ddmsoftware.periodictableexplorer.presentation.theme.categoryColors
import br.com.ddmsoftware.periodictableexplorer.utils.formatDensity
import br.com.ddmsoftware.periodictableexplorer.utils.formatNumber
import br.com.ddmsoftware.periodictableexplorer.utils.formatOxidationStates
import br.com.ddmsoftware.periodictableexplorer.utils.formatTemperatureK
import br.com.ddmsoftware.periodictableexplorer.utils.formattedAtomicMass
import br.com.ddmsoftware.periodictableexplorer.utils.prettyConfiguration

/** Conteúdo de detalhes de um elemento, usado na tela cheia (celular) e no painel lateral (tablet). */
@Composable
fun ElementDetailContent(
    element: Element,
    isFavorite: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onToggleFavorite: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = currentUiLocale()
    val na = stringResource(R.string.detail_not_available)
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("element_detail"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Header(element, isFavorite, hasPrevious, hasNext, onToggleFavorite, onPrevious, onNext)

        if (element.isPredicted) {
            Text(
                stringResource(R.string.detail_predicted_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Section(stringResource(R.string.detail_section_general)) {
            InfoRow(stringResource(R.string.detail_name_local), element.name)
            InfoRow(stringResource(R.string.detail_name_english), element.englishName)
            InfoRow(stringResource(R.string.detail_symbol), element.symbol)
            InfoRow(stringResource(R.string.detail_atomic_number), element.atomicNumber.toString())
            InfoRow(stringResource(R.string.detail_atomic_mass), element.formattedAtomicMass(locale))
            InfoRow(
                stringResource(R.string.detail_group),
                element.group?.toString() ?: stringResource(R.string.detail_group_f_block),
            )
            InfoRow(stringResource(R.string.detail_period), element.period.toString())
            InfoRow(stringResource(R.string.detail_block), element.block.name.lowercase())
            InfoRow(stringResource(R.string.detail_category), stringResource(element.category.labelRes()))
            InfoRow(stringResource(R.string.detail_state), stringResource(element.standardState.labelRes()))
            InfoRow(
                stringResource(R.string.detail_discovered),
                when (element.yearDiscovered) {
                    null -> na
                    Element.DISCOVERED_IN_ANTIQUITY -> stringResource(R.string.detail_discovered_ancient)
                    else -> element.yearDiscovered
                },
            )
            if (element.atomicMassIsMassNumber) {
                Text(
                    stringResource(R.string.detail_atomic_mass_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Section(stringResource(R.string.detail_section_physical)) {
            InfoRow(stringResource(R.string.detail_density), element.densityGPerCm3?.let { formatDensity(it, locale) } ?: na)
            InfoRow(stringResource(R.string.detail_melting_point), element.meltingPointK?.let { formatTemperatureK(it, locale) } ?: na)
            InfoRow(stringResource(R.string.detail_boiling_point), element.boilingPointK?.let { formatTemperatureK(it, locale) } ?: na)
            InfoRow(stringResource(R.string.detail_appearance), element.texts.appearance ?: na)
            InfoRow(stringResource(R.string.detail_conductivity), na)
        }

        Section(stringResource(R.string.detail_section_atomic)) {
            InfoRow(stringResource(R.string.detail_electron_configuration), prettyConfiguration(element.electronConfiguration))
            InfoRow(stringResource(R.string.detail_shells), element.electronsPerShell.joinToString(", "))
            InfoRow(
                stringResource(R.string.detail_electronegativity),
                element.electronegativityPauling?.let { formatNumber(it, 2, locale) } ?: na,
            )
            InfoRow(
                stringResource(R.string.detail_vdw_radius),
                element.vanDerWaalsRadiusPm?.let { "${formatNumber(it, 0, locale)} pm" } ?: na,
            )
            InfoRow(
                stringResource(R.string.detail_oxidation_states),
                element.oxidationStates.takeIf { it.isNotEmpty() }?.let(::formatOxidationStates) ?: na,
            )
            InfoRow(
                stringResource(R.string.detail_ionization_energy),
                element.ionizationEnergyEv?.let { "${formatNumber(it, 3, locale)} eV" } ?: na,
            )
            InfoRow(
                stringResource(R.string.detail_electron_affinity),
                element.electronAffinityEv?.let { "${formatNumber(it, 3, locale)} eV" } ?: na,
            )
        }

        Section(stringResource(R.string.detail_section_education)) {
            Paragraph(stringResource(R.string.detail_uses), element.texts.uses ?: na)
            Paragraph(stringResource(R.string.detail_occurrence), element.texts.occurrence ?: na)
            Paragraph(stringResource(R.string.detail_industry), element.texts.industry ?: na)
            Paragraph(stringResource(R.string.detail_nature), element.texts.natureAndLife ?: na)
            Paragraph(stringResource(R.string.detail_curiosity), element.texts.curiosity ?: na)
            Paragraph(stringResource(R.string.detail_everyday), element.texts.everyday ?: na)
        }

        Text(
            stringResource(R.string.detail_sources),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Header(
    element: Element,
    isFavorite: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onToggleFavorite: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val colors = categoryColors(element.category, LocalDarkTheme.current)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(color = colors.container, contentColor = colors.content, shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.size(88.dp).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(element.atomicNumber.toString(), style = MaterialTheme.typography.labelMedium, modifier = Modifier.align(Alignment.Start))
                Text(element.symbol, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                element.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(element.category.labelRes()), style = MaterialTheme.typography.bodyMedium)
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious, enabled = hasPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.detail_previous))
        }
        IconButton(onClick = onNext, enabled = hasNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.detail_next))
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("favorite_toggle")) {
            Icon(
                if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                stringResource(if (isFavorite) R.string.detail_remove_favorite else R.string.detail_add_favorite),
                tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() },
            )
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
        HorizontalDivider(Modifier.padding(top = 6.dp), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun Paragraph(title: String, text: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
