package br.com.ddmsoftware.periodictableexplorer.presentation.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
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
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    observeElements: ObserveElementsUseCase,
    private val favorites: FavoritesRepository,
) : ViewModel() {
    private val localeTag = MutableStateFlow<String?>(null)

    /** Favoritos em ordem de número atômico; null enquanto carrega. */
    val favoriteElements: StateFlow<List<Element>?> = combine(
        localeTag.filterNotNull().flatMapLatest { observeElements(it) },
        favorites.observeFavoriteNumbers(),
    ) { elements, favs -> elements.filter { it.atomicNumber in favs } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onLocaleChanged(tag: String) { localeTag.value = tag }

    fun remove(atomicNumber: Int) {
        viewModelScope.launch { favorites.setFavorite(atomicNumber, false) }
    }
}
