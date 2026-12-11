package br.com.ddmsoftware.periodictableexplorer.data.seed

import br.com.ddmsoftware.periodictableexplorer.data.entities.ContentVersionEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementTextEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** Fonte de tempo injetável (facilita testes). */
fun interface TimeSource {
    fun nowMs(): Long
}

/** Onde o conteúdo é gravado. Implementado sobre o Room em [RoomContentStore]. */
interface ContentStore {
    suspend fun currentVersion(): Int
    suspend fun replaceContent(
        version: ContentVersionEntity,
        elements: List<ElementEntity>,
        texts: List<ElementTextEntity>,
    )
}

/**
 * Carrega o conteúdo científico empacotado no banco local.
 *
 * Idempotente: só grava quando a versão empacotada é maior que a instalada,
 * e a gravação é um upsert em transação, então rodar várias vezes não duplica nada.
 * Nunca toca em tabelas de dados do usuário (favoritos, estatísticas).
 */
@Singleton
class ContentSeeder @Inject constructor(
    private val source: SeedSource,
    private val store: ContentStore,
    private val timeSource: TimeSource,
) {
    private val mutex = Mutex()

    sealed interface Outcome {
        data class Applied(val version: Int) : Outcome
        data class UpToDate(val version: Int) : Outcome
    }

    suspend fun seedIfNeeded(): Outcome = mutex.withLock {
        val seed = source.readElements()
        val installed = store.currentVersion()
        if (installed >= seed.dataVersion) return Outcome.UpToDate(installed)

        val elements = seed.elements.map { it.toEntity() }
        val known = elements.map { it.atomicNumber }.toSet()
        val texts = source.readTexts().flatMap { pack ->
            pack.elements.mapNotNull { (key, text) ->
                val z = key.toIntOrNull() ?: return@mapNotNull null
                if (z !in known) return@mapNotNull null
                ElementTextEntity(
                    atomicNumber = z,
                    locale = pack.locale,
                    name = text.name,
                    appearance = text.appearance,
                    uses = text.uses,
                    occurrence = text.occurrence,
                    industry = text.industry,
                    natureAndLife = text.natureAndLife,
                    curiosity = text.curiosity,
                    everyday = text.everyday,
                )
            }
        }
        store.replaceContent(
            version = ContentVersionEntity(dataVersion = seed.dataVersion, appliedAtEpochMs = timeSource.nowMs()),
            elements = elements,
            texts = texts,
        )
        Outcome.Applied(seed.dataVersion)
    }
}

internal fun ElementSeed.toEntity() = ElementEntity(
    atomicNumber = atomicNumber,
    symbol = symbol,
    atomicMass = atomicMass,
    atomicMassIsMassNumber = atomicMassIsMassNumber,
    groupNumber = group,
    period = period,
    block = block,
    category = category,
    standardState = standardState,
    electronConfiguration = electronConfiguration,
    electronegativityPauling = electronegativityPauling,
    isPredicted = predicted,
    densityGPerCm3 = densityGPerCm3,
    meltingPointK = meltingPointK,
    boilingPointK = boilingPointK,
    vanDerWaalsRadiusPm = vanDerWaalsRadiusPm,
    oxidationStates = oxidationStates.joinToString(","),
    ionizationEnergyEv = ionizationEnergyEv,
    electronAffinityEv = electronAffinityEv,
    yearDiscovered = yearDiscovered,
)
