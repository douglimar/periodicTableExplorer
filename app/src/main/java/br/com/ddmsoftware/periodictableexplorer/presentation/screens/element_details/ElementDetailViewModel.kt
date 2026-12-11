package br.com.ddmsoftware.periodictableexplorer.presentation.screens.element_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import br.com.ddmsoftware.periodictableexplorer.domain.repository.FavoritesRepository
import br.com.ddmsoftware.periodictableexplorer.domain.usecase.ObserveElementsUseCase
import br.com.ddmsoftware.periodictableexplorer.presentation.navigation.ElementDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ElementDetailUiState(
    val element: Element? = null,
    val isFavorite: Boolean = false,
    val hasPrevious: Boolean = false,
    val hasNext: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ElementDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeElements: ObserveElementsUseCase,
    private val favorites: FavoritesRepository,
) : ViewModel() {

    private val localeTag = MutableStateFlow<String?>(null)
    private val atomicNumber = MutableStateFlow(
        savedStateHandle.get<Int>(KEY_NUMBER) ?: savedStateHandle.toRoute<ElementDetailRoute>().atomicNumber,
    )
    private val handle = savedStateHandle

    val uiState: StateFlow<ElementDetailUiState> = combine(
        localeTag.filterNotNull().flatMapLatest { observeElements(it) },
        atomicNumber,
        favorites.observeFavoriteNumbers(),
    ) { elements, z, favs ->
        ElementDetailUiState(
            element = elements.firstOrNull { it.atomicNumber == z },
            isFavorite = z in favs,
            hasPrevious = z > 1,
            hasNext = z < elements.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ElementDetailUiState())

    fun onLocaleChanged(tag: String) { localeTag.value = tag }

    fun showPrevious() = move(-1)
    fun showNext() = move(+1)

    private fun move(delta: Int) {
        val target = (atomicNumber.value + delta).coerceIn(1, 118)
        atomicNumber.value = target
        handle[KEY_NUMBER] = target
    }

    fun toggleFavorite() {
        val state = uiState.value
        val element = state.element ?: return
        viewModelScope.launch { favorites.setFavorite(element.atomicNumber, !state.isFavorite) }
    }

    private companion object {
        const val KEY_NUMBER = "current_atomic_number"
    }
}
