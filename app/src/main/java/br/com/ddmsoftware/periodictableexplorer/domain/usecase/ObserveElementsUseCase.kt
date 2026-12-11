package br.com.ddmsoftware.periodictableexplorer.domain.usecase

import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import br.com.ddmsoftware.periodictableexplorer.domain.repository.ElementRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveElementsUseCase @Inject constructor(
    private val repository: ElementRepository,
) {
    operator fun invoke(localeTag: String): Flow<List<Element>> = repository.observeElements(localeTag)
}
