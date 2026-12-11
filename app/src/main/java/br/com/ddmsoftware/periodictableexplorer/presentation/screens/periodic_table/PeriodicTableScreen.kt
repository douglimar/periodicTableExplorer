package br.com.ddmsoftware.periodictableexplorer.presentation.screens.periodic_table

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.presentation.components.AdBanner
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementCategory
import br.com.ddmsoftware.periodictableexplorer.domain.model.StandardState
import br.com.ddmsoftware.periodictableexplorer.domain.model.TablePosition
import br.com.ddmsoftware.periodictableexplorer.localization.currentContentLocaleTag
import br.com.ddmsoftware.periodictableexplorer.presentation.components.CategorySwatch
import br.com.ddmsoftware.periodictableexplorer.presentation.components.ElementCell
import br.com.ddmsoftware.periodictableexplorer.presentation.components.labelRes
import br.com.ddmsoftware.periodictableexplorer.presentation.screens.element_details.ElementDetailContent

/** Largura a partir da qual a tela mostra tabela e detalhes lado a lado (tablets). */
private val TWO_PANE_MIN_WIDTH = 840.dp

@Composable
fun PeriodicTableScreen(
    onOpenElement: (Int) -> Unit,
    onOpenFavorites: () -> Unit,
    viewModel: PeriodicTableViewModel = hiltViewModel(),
) {
    val tag = currentContentLocaleTag()
    LaunchedEffect(tag) { viewModel.onLocaleChanged(tag) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val twoPane = maxWidth >= TWO_PANE_MIN_WIDTH
            val onElementClick: (Int) -> Unit = { z -> if (twoPane) viewModel.select(z) else onOpenElement(z) }
            if (twoPane) {
                Row(Modifier.fillMaxSize()) {
                    TablePane(state, viewModel, onElementClick, onOpenFavorites, Modifier.weight(1f))
                    VerticalDivider()
                    Box(Modifier.width(400.dp).fillMaxHeight().testTag("detail_pane")) {
                        val selected = state.selected
                        if (selected == null) {
                            Text(
                                stringResource(R.string.table_select_hint),
                                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        } else {
                            ElementDetailContent(
                                element = selected,
                                isFavorite = selected.atomicNumber in state.favorites,
                                hasPrevious = selected.atomicNumber > 1,
                                hasNext = selected.atomicNumber < state.elements.size,
                                onToggleFavorite = { viewModel.toggleFavorite(selected.atomicNumber) },
                                onPrevious = { viewModel.selectRelative(-1) },
                                onNext = { viewModel.selectRelative(+1) },
                            )
                        }
                    }
                }
            } else {
                TablePane(state, viewModel, onElementClick, onOpenFavorites, Modifier.fillMaxSize())
            }
        }
        // Banner fora da tabela, com rótulo "Anúncio" e espaço antes da barra de navegação.
        AdBanner()
    }
}

@Composable
private fun TablePane(
    state: PeriodicTableUiState,
    viewModel: PeriodicTableViewModel,
    onElementClick: (Int) -> Unit,
    onOpenFavorites: () -> Unit,
    modifier: Modifier,
) {
    var showFilters by rememberSaveable { mutableStateOf(false) }
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = state.filter.query,
                onValueChange = viewModel::onQueryChanged,
                modifier = Modifier.weight(1f).testTag("search_field"),
                singleLine = true,
                placeholder = { Text(stringResource(R.string.table_search_hint), maxLines = 1) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.filter.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChanged("") }) {
                            Icon(Icons.Filled.Clear, stringResource(R.string.table_clear_search))
                        }
                    }
                },
            )
            IconButton(onClick = { showFilters = !showFilters }, modifier = Modifier.testTag("filters_button")) {
                Icon(Icons.AutoMirrored.Filled.List, stringResource(R.string.table_filters))
            }
            IconButton(onClick = onOpenFavorites, modifier = Modifier.testTag("favorites_button")) {
                Icon(Icons.Filled.Favorite, stringResource(R.string.table_favorites))
            }
        }

        AnimatedVisibility(showFilters) {
            FiltersPanel(state, viewModel)
        }

        Legend(state.highlightedCategory, viewModel::toggleHighlight)

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.table_loading), modifier = Modifier.padding(top = 12.dp))
                }
            }
            state.filter.hasQuery -> SearchResults(state, onElementClick)
            else -> {
                ZoomControls(state.zoom, viewModel::setZoom)
                PeriodicTableGrid(
                    state = state,
                    cellSize = 64.dp * state.zoom,
                    onElementClick = onElementClick,
                    onZoom = { factor -> viewModel.setZoom(state.zoom * factor) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FiltersPanel(state: PeriodicTableUiState, viewModel: PeriodicTableViewModel) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(stringResource(R.string.filter_family), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ElementCategory.entries.forEach { c ->
                FilterChip(
                    selected = c in state.filter.categories,
                    onClick = { viewModel.toggleCategoryFilter(c) },
                    label = { Text(stringResource(c.labelRes())) },
                    leadingIcon = { CategorySwatch(c, 16.dp) },
                )
            }
        }
        Text(stringResource(R.string.filter_state), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(StandardState.SOLID, StandardState.LIQUID, StandardState.GAS, StandardState.UNKNOWN).forEach { s ->
                FilterChip(
                    selected = s in state.filter.states,
                    onClick = { viewModel.toggleStateFilter(s) },
                    label = { Text(stringResource(s.labelRes())) },
                )
            }
        }
        TextButton(onClick = viewModel::clearFilters) { Text(stringResource(R.string.table_all_elements)) }
        HorizontalDivider()
    }
}

@Composable
private fun Legend(highlighted: ElementCategory?, onToggle: (ElementCategory) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Text(
            stringResource(R.string.table_legend),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ElementCategory.entries.forEach { c ->
                val isOn = highlighted == c
                Row(
                    Modifier
                        .heightIn(min = 40.dp)
                        .then(
                            if (isOn) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                            else Modifier,
                        )
                        .clickable { onToggle(c) }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategorySwatch(c)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(c.labelRes()), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ZoomControls(zoom: Float, onZoom: (Float) -> Unit) {
    Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        val outLabel = stringResource(R.string.table_zoom_out)
        val inLabel = stringResource(R.string.table_zoom_in)
        val resetLabel = stringResource(R.string.table_zoom_reset)
        TextButton(onClick = { onZoom(zoom - 0.2f) }, modifier = Modifier.semantics { contentDescription = outLabel }) {
            Text("−", fontSize = 20.sp)
        }
        TextButton(onClick = { onZoom(1f) }, modifier = Modifier.semantics { contentDescription = resetLabel }) {
            Text("${(zoom * 100).toInt()}%")
        }
        TextButton(onClick = { onZoom(zoom + 0.2f) }, modifier = Modifier.semantics { contentDescription = inLabel }) {
            Text("+", fontSize = 20.sp)
        }
    }
}

@Composable
private fun SearchResults(state: PeriodicTableUiState, onElementClick: (Int) -> Unit) {
    if (state.matching.isEmpty()) {
        Text(stringResource(R.string.table_no_results), modifier = Modifier.padding(24.dp))
        return
    }
    Text(
        stringResource(R.string.table_results_count, state.matching.size),
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    )
    LazyColumn(Modifier.fillMaxSize().testTag("search_results")) {
        items(state.matching, key = { it.atomicNumber }) { e ->
            ResultRow(e, e.atomicNumber in state.favorites) { onElementClick(e.atomicNumber) }
        }
    }
}

@Composable
private fun ResultRow(element: Element, favorite: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ElementCell(element, 56.dp, favorite = favorite)
        Spacer(Modifier.width(16.dp))
        Column {
            Text(element.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "${element.symbol} · ${element.atomicNumber} · ${stringResource(element.category.labelRes())}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** Grade 18 × 10 com rolagem nos dois sentidos e zoom por pinça ou pelos botões. */
@Composable
fun PeriodicTableGrid(
    state: PeriodicTableUiState,
    cellSize: Dp,
    onElementClick: (Int) -> Unit,
    onZoom: (Float) -> Unit,
) {
    val gap = 3.dp
    val currentOnZoom by rememberUpdatedState(onZoom)
    Box(
        Modifier
            .fillMaxSize()
            .testTag("periodic_table_grid")
            .pointerInput(Unit) {
                // Pinça com dois dedos muda o zoom; um dedo continua rolando a tabela.
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.count { it.pressed } >= 2) {
                            val zoom = event.calculateZoom()
                            if (zoom != 1f) {
                                currentOnZoom(zoom)
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .verticalScroll(rememberScrollState())
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            for (row in 1..TablePosition.ROWS) {
                if (row == 8) {
                    Spacer(Modifier.size(cellSize / 3))
                    continue
                }
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    for (col in 1..TablePosition.COLUMNS) {
                        val element = state.cells[TablePosition(row, col)]
                        when {
                            element != null -> ElementCell(
                                element = element,
                                size = cellSize,
                                selected = element.atomicNumber == state.selectedNumber,
                                dimmed = state.isDimmed(element),
                                favorite = element.atomicNumber in state.favorites,
                                onClick = { onElementClick(element.atomicNumber) },
                            )
                            row == 6 && col == 3 -> SeriesMarker(
                                stringResource(R.string.table_lanthanides_placeholder),
                                stringResource(R.string.table_lanthanides),
                                cellSize,
                            )
                            row == 7 && col == 3 -> SeriesMarker(
                                stringResource(R.string.table_actinides_placeholder),
                                stringResource(R.string.table_actinides),
                                cellSize,
                            )
                            else -> Spacer(Modifier.size(cellSize))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeriesMarker(range: String, label: String, size: Dp) {
    Box(
        Modifier
            .size(size)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .semantics { contentDescription = "$label $range" },
        contentAlignment = Alignment.Center,
    ) {
        Text(range, fontSize = (10 * size.value / 64f).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
