package com.periodicexplorer.domain.model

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
) {
    val electronsPerShell: List<Int> get() = ElectronShells.fromConfiguration(electronConfiguration)
    val tablePosition: TablePosition get() = TablePosition.of(atomicNumber, group, period)
}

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
