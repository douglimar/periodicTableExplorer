package com.periodicexplorer.data.entities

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
)

/** Versão do conteúdo científico gravado (linha única, id = 0). */
@Entity(tableName = "content_version", primaryKeys = ["id"])
data class ContentVersionEntity(
    val id: Int = 0,
    val dataVersion: Int,
    val appliedAtEpochMs: Long,
)
