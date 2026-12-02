package com.periodicexplorer.data.entities

import androidx.room.Entity

/**
 * Dados do usuário. Ficam em tabelas próprias, sem chave estrangeira para o conteúdo,
 * para que atualizações dos dados científicos nunca apaguem favoritos.
 */
@Entity(tableName = "favorite_elements", primaryKeys = ["atomicNumber"])
data class FavoriteElementEntity(
    val atomicNumber: Int,
    val addedAtEpochMs: Long,
    /** Reservado para anotações pessoais futuras. */
    val note: String? = null,
)
