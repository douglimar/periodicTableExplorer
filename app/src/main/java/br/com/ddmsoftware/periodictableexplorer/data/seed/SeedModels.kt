package br.com.ddmsoftware.periodictableexplorer.data.seed

import kotlinx.serialization.Serializable

@Serializable
data class ElementsSeed(
    val dataVersion: Int,
    val sources: List<SourceSeed>,
    val fieldSources: Map<String, String>,
    val elements: List<ElementSeed>,
)

@Serializable
data class SourceSeed(val id: String, val title: String, val url: String)

@Serializable
data class ElementSeed(
    val atomicNumber: Int,
    val symbol: String,
    val atomicMass: Double,
    val atomicMassIsMassNumber: Boolean,
    val group: Int? = null,
    val period: Int,
    val block: String,
    val category: String,
    val standardState: String,
    val electronConfiguration: String,
    val electronegativityPauling: Double? = null,
    val predicted: Boolean = false,
    val densityGPerCm3: Double? = null,
    val meltingPointK: Double? = null,
    val boilingPointK: Double? = null,
    val vanDerWaalsRadiusPm: Double? = null,
    val oxidationStates: List<Int> = emptyList(),
    val ionizationEnergyEv: Double? = null,
    val electronAffinityEv: Double? = null,
    val yearDiscovered: String? = null,
)

@Serializable
data class ElementTextsSeed(
    val locale: String,
    val elements: Map<String, ElementTextSeed>,
)

@Serializable
data class ElementTextSeed(
    val name: String,
    val appearance: String? = null,
    val uses: String? = null,
    val occurrence: String? = null,
    val industry: String? = null,
    val natureAndLife: String? = null,
    val curiosity: String? = null,
    val everyday: String? = null,
)
