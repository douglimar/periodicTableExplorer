package br.com.ddmsoftware.periodictableexplorer.domain.model

/** Elemento químico já com os textos no idioma atual do app. */
data class Element(
    val atomicNumber: Int,
    val symbol: String,
    val name: String,
    val atomicMass: Double,
    val atomicMassIsMassNumber: Boolean,
    val group: Int?,
    val period: Int,
    val block: Block,
    val category: ElementCategory,
    val standardState: StandardState,
    val electronConfiguration: String,
    val electronegativityPauling: Double?,
    val isPredicted: Boolean,
    val densityGPerCm3: Double? = null,
    val meltingPointK: Double? = null,
    val boilingPointK: Double? = null,
    val vanDerWaalsRadiusPm: Double? = null,
    val oxidationStates: List<Int> = emptyList(),
    val ionizationEnergyEv: Double? = null,
    val electronAffinityEv: Double? = null,
    /** Ano de descoberta; [DISCOVERED_IN_ANTIQUITY] para elementos conhecidos desde a Antiguidade. */
    val yearDiscovered: String? = null,
    /** Nome em inglês, sempre disponível (a especificação pede nome em português e em inglês). */
    val englishName: String = name,
    val texts: ElementTexts = ElementTexts(),
) {
    companion object {
        const val DISCOVERED_IN_ANTIQUITY = "ancient"
    }

    val electronsPerShell: List<Int> get() = ElectronShells.fromConfiguration(electronConfiguration)
    val tablePosition: TablePosition get() = TablePosition.of(atomicNumber, group, period)
}

/** Conteúdo educativo no idioma atual (cada campo pode faltar). */
data class ElementTexts(
    val appearance: String? = null,
    val uses: String? = null,
    val occurrence: String? = null,
    val industry: String? = null,
    val natureAndLife: String? = null,
    val curiosity: String? = null,
    val everyday: String? = null,
)

enum class Block { S, P, D, F }

enum class ElementCategory(val key: String) {
    ALKALI_METAL("alkali_metal"),
    ALKALINE_EARTH_METAL("alkaline_earth_metal"),
    TRANSITION_METAL("transition_metal"),
    POST_TRANSITION_METAL("post_transition_metal"),
    METALLOID("metalloid"),
    NONMETAL("nonmetal"),
    HALOGEN("halogen"),
    NOBLE_GAS("noble_gas"),
    LANTHANIDE("lanthanide"),
    ACTINIDE("actinide");

    companion object {
        fun fromKey(key: String): ElementCategory =
            entries.firstOrNull { it.key == key } ?: error("Categoria desconhecida: $key")
    }
}

enum class StandardState(val key: String) {
    SOLID("solid"), LIQUID("liquid"), GAS("gas"), UNKNOWN("unknown");

    companion object {
        fun fromKey(key: String): StandardState = entries.firstOrNull { it.key == key } ?: UNKNOWN
    }
}
