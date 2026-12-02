package com.periodicexplorer.presentation.screens.periodic_table

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.periodicexplorer.domain.model.Element
import com.periodicexplorer.domain.model.TablePosition
import com.periodicexplorer.domain.usecase.ObserveElementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface PeriodicTableUiState {
    data object Loading : PeriodicTableUiState
    data class Ready(val cells: Map<TablePosition, Element>) : PeriodicTableUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PeriodicTableViewModel @Inject constructor(
    observeElements: ObserveElementsUseCase,
) : ViewModel() {

    private val localeTag = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PeriodicTableUiState> = localeTag
        .filterNotNull()
        .flatMapLatest { observeElements(it) }
        .map { elements ->
            if (elements.isEmpty()) PeriodicTableUiState.Loading
            else PeriodicTableUiState.Ready(elements.associateBy { it.tablePosition })
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PeriodicTableUiState.Loading)

    fun onLocaleChanged(tag: String) {
        localeTag.value = tag
    }
}
