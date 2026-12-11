package br.com.ddmsoftware.periodictableexplorer.presentation.screens.periodic_table

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementCategory
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementFilter
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementSearch
import br.com.ddmsoftware.periodictableexplorer.domain.model.StandardState
import br.com.ddmsoftware.periodictableexplorer.domain.model.TablePosition
import br.com.ddmsoftware.periodictableexplorer.domain.repository.FavoritesRepository
import br.com.ddmsoftware.periodictableexplorer.domain.usecase.ObserveElementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PeriodicTableUiState(
    val loading: Boolean = true,
    val elements: List<Element> = emptyList(),
    val cells: Map<TablePosition, Element> = emptyMap(),
    val filter: ElementFilter = ElementFilter(),
    /** Elementos visíveis após pesquisa e filtros (todos, se nada estiver ativo). */
    val matching: List<Element> = emptyList(),
    val matchingNumbers: Set<Int> = emptySet(),
    val highlightedCategory: ElementCategory? = null,
    val favorites: Set<Int> = emptySet(),
    val selectedNumber: Int? = null,
    val zoom: Float = 1f,
) {
    val selected: Element? get() = selectedNumber?.let { n -> elements.firstOrNull { it.atomicNumber == n } }

    /** Um card fica esmaecido quando não atende ao filtro ou à categoria destacada. */
    fun isDimmed(e: Element): Boolean =
        (filter.hasFilters && e.atomicNumber !in matchingNumbers) ||
            (highlightedCategory != null && e.category != highlightedCategory)
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PeriodicTableViewModel @Inject constructor(
    observeElements: ObserveElementsUseCase,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val localeTag = MutableStateFlow<String?>(null)
    private val ui = MutableStateFlow(LocalUi())

    private data class LocalUi(
        val filter: ElementFilter = ElementFilter(),
        val highlighted: ElementCategory? = null,
        val selected: Int? = null,
        val zoom: Float = 1f,
    )

    val uiState: StateFlow<PeriodicTableUiState> = combine(
        localeTag.filterNotNull().flatMapLatest { observeElements(it) },
        favoritesRepository.observeFavoriteNumbers(),
        ui,
    ) { elements, favorites, local ->
        val matching = ElementSearch.search(elements, local.filter)
        PeriodicTableUiState(
            loading = elements.isEmpty(),
            elements = elements,
            cells = elements.associateBy { it.tablePosition },
            filter = local.filter,
            matching = matching,
            matchingNumbers = matching.map { it.atomicNumber }.toSet(),
            highlightedCategory = local.highlighted,
            favorites = favorites,
            selectedNumber = local.selected,
            zoom = local.zoom,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PeriodicTableUiState())

    fun onLocaleChanged(tag: String) { localeTag.value = tag }

    fun onQueryChanged(query: String) = ui.update { it.copy(filter = it.filter.copy(query = query)) }

    fun toggleCategoryFilter(category: ElementCategory) = ui.update {
        val c = it.filter.categories
        it.copy(filter = it.filter.copy(categories = if (category in c) c - category else c + category))
    }

    fun toggleStateFilter(state: StandardState) = ui.update {
        val s = it.filter.states
        it.copy(filter = it.filter.copy(states = if (state in s) s - state else s + state))
    }

    /** "Todos os elementos": limpa pesquisa, filtros e destaque. */
    fun clearFilters() = ui.update { it.copy(filter = ElementFilter(), highlighted = null) }

    fun toggleHighlight(category: ElementCategory) =
        ui.update { it.copy(highlighted = if (it.highlighted == category) null else category) }

    fun select(atomicNumber: Int?) = ui.update { it.copy(selected = atomicNumber) }

    fun selectRelative(delta: Int) = ui.update { s ->
        s.copy(selected = ((s.selected ?: 1) + delta).coerceIn(1, 118))
    }

    fun setZoom(zoom: Float) = ui.update { it.copy(zoom = zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)) }

    fun toggleFavorite(atomicNumber: Int) {
        val isFavorite = atomicNumber in uiState.value.favorites
        viewModelScope.launch { favoritesRepository.setFavorite(atomicNumber, !isFavorite) }
    }

    companion object {
        const val MIN_ZOOM = 0.6f
        const val MAX_ZOOM = 2.2f
    }
}
