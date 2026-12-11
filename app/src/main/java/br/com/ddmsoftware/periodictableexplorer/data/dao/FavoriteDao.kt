package br.com.ddmsoftware.periodictableexplorer.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import br.com.ddmsoftware.periodictableexplorer.data.entities.FavoriteElementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_elements ORDER BY addedAtEpochMs DESC")
    fun observeFavorites(): Flow<List<FavoriteElementEntity>>

    @Upsert
    suspend fun upsert(favorite: FavoriteElementEntity)

    @Query("DELETE FROM favorite_elements WHERE atomicNumber = :atomicNumber")
    suspend fun delete(atomicNumber: Int)

    @Query("DELETE FROM favorite_elements")
    suspend fun deleteAll()
}
