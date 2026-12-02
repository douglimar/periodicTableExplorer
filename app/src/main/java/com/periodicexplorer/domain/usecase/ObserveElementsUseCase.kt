package com.periodicexplorer.domain.usecase

import com.periodicexplorer.domain.model.Element
import com.periodicexplorer.domain.repository.ElementRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveElementsUseCase @Inject constructor(
    private val repository: ElementRepository,
) {
    operator fun invoke(localeTag: String): Flow<List<Element>> = repository.observeElements(localeTag)
}
