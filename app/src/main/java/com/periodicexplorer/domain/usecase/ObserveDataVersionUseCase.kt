package com.periodicexplorer.domain.usecase

import com.periodicexplorer.domain.repository.ElementRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDataVersionUseCase @Inject constructor(
    private val repository: ElementRepository,
) {
    operator fun invoke(): Flow<Int> = repository.observeDataVersion()
}
