package br.com.ddmsoftware.periodictableexplorer.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import br.com.ddmsoftware.periodictableexplorer.data.entities.ContentVersionEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementTextEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ElementDao {
    @Query("SELECT * FROM elements ORDER BY atomicNumber")
    abstract fun observeElements(): Flow<List<ElementEntity>>

    @Query("SELECT * FROM element_texts WHERE locale = :locale OR locale = :fallback")
    abstract fun observeTexts(locale: String, fallback: String): Flow<List<ElementTextEntity>>

    @Query("SELECT dataVersion FROM content_version WHERE id = 0")
    abstract suspend fun currentVersion(): Int?

    @Query("SELECT COALESCE((SELECT dataVersion FROM content_version WHERE id = 0), 0)")
    abstract fun observeVersion(): Flow<Int>

    @Upsert
    abstract suspend fun upsertElements(elements: List<ElementEntity>)

    @Upsert
    abstract suspend fun upsertTexts(texts: List<ElementTextEntity>)

    @Upsert
    abstract suspend fun upsertVersion(version: ContentVersionEntity)

    @Query("DELETE FROM elements WHERE atomicNumber NOT IN (:keep)")
    abstract suspend fun deleteElementsNotIn(keep: List<Int>)

    /** Aplica um pacote de conteúdo de forma atômica. Não toca em tabelas do usuário. */
    @Transaction
    open suspend fun replaceContent(
        version: ContentVersionEntity,
        elements: List<ElementEntity>,
        texts: List<ElementTextEntity>,
    ) {
        upsertElements(elements)
        deleteElementsNotIn(elements.map { it.atomicNumber })
        upsertTexts(texts)
        upsertVersion(version)
    }
}
