package com.periodicexplorer.domain.repository

import com.periodicexplorer.domain.model.Element
import kotlinx.coroutines.flow.Flow

interface ElementRepository {
    /** Todos os elementos, ordenados por número atômico, no idioma [localeTag]. */
    fun observeElements(localeTag: String): Flow<List<Element>>

    /** Versão dos dados científicos instalada no banco local (0 se ainda não carregado). */
    fun observeDataVersion(): Flow<Int>
}
