package com.periodicexplorer.data.repository

import com.periodicexplorer.data.dao.ElementDao
import com.periodicexplorer.data.entities.ElementEntity
import com.periodicexplorer.data.entities.ElementTextEntity
import com.periodicexplorer.domain.model.Block
import com.periodicexplorer.domain.model.Element
import com.periodicexplorer.domain.model.ElementCategory
import com.periodicexplorer.domain.model.ElementTexts
import com.periodicexplorer.domain.model.StandardState
import com.periodicexplorer.domain.repository.ElementRepository
import com.periodicexplorer.localization.AppLocales
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class ElementRepositoryImpl @Inject constructor(
    private val dao: ElementDao,
) : ElementRepository {

    override fun observeElements(localeTag: String): Flow<List<Element>> =
        combine(
            dao.observeElements(),
            dao.observeTexts(localeTag, AppLocales.FALLBACK),
        ) { elements, texts -> mergeWithTexts(elements, texts, localeTag) }
            .distinctUntilChanged()

    override fun observeDataVersion(): Flow<Int> = dao.observeVersion()

    companion object {
        /** Junta dados e textos, usando o idioma padrão campo a campo quando faltar tradução. */
        fun mergeWithTexts(
            elements: List<ElementEntity>,
            texts: List<ElementTextEntity>,
            localeTag: String,
        ): List<Element> {
            val preferred = texts.filter { it.locale == localeTag }.associateBy { it.atomicNumber }
            val fallback = texts.filter { it.locale == AppLocales.FALLBACK }.associateBy { it.atomicNumber }
            return elements.map { e ->
                val p = preferred[e.atomicNumber]
                val f = fallback[e.atomicNumber]
                e.toDomain(
                    name = p?.name ?: f?.name ?: e.symbol,
                    englishName = f?.name ?: p?.name ?: e.symbol,
                    texts = ElementTexts(
                        appearance = p?.appearance ?: f?.appearance,
                        uses = p?.uses ?: f?.uses,
                        occurrence = p?.occurrence ?: f?.occurrence,
                        industry = p?.industry ?: f?.industry,
                        natureAndLife = p?.natureAndLife ?: f?.natureAndLife,
                        curiosity = p?.curiosity ?: f?.curiosity,
                        everyday = p?.everyday ?: f?.everyday,
                    ),
                )
            }
        }
    }
}

internal fun ElementEntity.toDomain(
    name: String,
    englishName: String = name,
    texts: ElementTexts = ElementTexts(),
) = Element(
    atomicNumber = atomicNumber,
    symbol = symbol,
    name = name,
    atomicMass = atomicMass,
    atomicMassIsMassNumber = atomicMassIsMassNumber,
    group = groupNumber,
    period = period,
    block = Block.valueOf(block.uppercase()),
    category = ElementCategory.fromKey(category),
    standardState = StandardState.fromKey(standardState),
    electronConfiguration = electronConfiguration,
    electronegativityPauling = electronegativityPauling,
    isPredicted = isPredicted,
    densityGPerCm3 = densityGPerCm3,
    meltingPointK = meltingPointK,
    boilingPointK = boilingPointK,
    vanDerWaalsRadiusPm = vanDerWaalsRadiusPm,
    oxidationStates = oxidationStates.split(",").mapNotNull { it.trim().toIntOrNull() },
    ionizationEnergyEv = ionizationEnergyEv,
    electronAffinityEv = electronAffinityEv,
    yearDiscovered = yearDiscovered,
    englishName = englishName,
    texts = texts,
)
