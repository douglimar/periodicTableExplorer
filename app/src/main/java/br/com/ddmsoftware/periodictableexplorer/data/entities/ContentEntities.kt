package br.com.ddmsoftware.periodictableexplorer.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/** Dados científicos de um elemento (conteúdo empacotado; substituível em atualizações). */
@Entity(tableName = "elements", primaryKeys = ["atomicNumber"])
data class ElementEntity(
    val atomicNumber: Int,
    val symbol: String,
    val atomicMass: Double,
    val atomicMassIsMassNumber: Boolean,
    val groupNumber: Int?,
    val period: Int,
    val block: String,
    val category: String,
    val standardState: String,
    val electronConfiguration: String,
    val electronegativityPauling: Double?,
    val isPredicted: Boolean,
    val densityGPerCm3: Double? = null,
    val meltingPointK: Double? = null,
    val boilingPointK: Double? = null,
    val vanDerWaalsRadiusPm: Double? = null,
    /** Estados de oxidação separados por vírgula, ex.: "3,2". */
    val oxidationStates: String = "",
    val ionizationEnergyEv: Double? = null,
    val electronAffinityEv: Double? = null,
    /** Ano de descoberta, "ancient" para elementos conhecidos desde a Antiguidade, ou nulo. */
    val yearDiscovered: String? = null,
)

/** Textos traduzíveis de um elemento, um registro por idioma. */
@Entity(
    tableName = "element_texts",
    primaryKeys = ["atomicNumber", "locale"],
    foreignKeys = [
        ForeignKey(
            entity = ElementEntity::class,
            parentColumns = ["atomicNumber"],
            childColumns = ["atomicNumber"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("locale")],
)
data class ElementTextEntity(
    val atomicNumber: Int,
    val locale: String,
    val name: String,
    val appearance: String? = null,
    val uses: String? = null,
    val occurrence: String? = null,
    val industry: String? = null,
    val natureAndLife: String? = null,
    val curiosity: String? = null,
    val everyday: String? = null,
)

/** Versão do conteúdo científico gravado (linha única, id = 0). */
@Entity(tableName = "content_version", primaryKeys = ["id"])
data class ContentVersionEntity(
    val id: Int = 0,
    val dataVersion: Int,
    val appliedAtEpochMs: Long,
)
