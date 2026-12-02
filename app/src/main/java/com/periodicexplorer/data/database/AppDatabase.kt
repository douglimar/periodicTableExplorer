package com.periodicexplorer.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.periodicexplorer.data.dao.ElementDao
import com.periodicexplorer.data.dao.FavoriteDao
import com.periodicexplorer.data.dao.QuizDao
import com.periodicexplorer.data.entities.ContentVersionEntity
import com.periodicexplorer.data.entities.ElementEntity
import com.periodicexplorer.data.entities.ElementTextEntity
import com.periodicexplorer.data.entities.FavoriteElementEntity
import com.periodicexplorer.data.entities.QuizSessionEntity
import com.periodicexplorer.data.entities.UserStatisticsEntity

@Database(
    entities = [
        ElementEntity::class,
        ElementTextEntity::class,
        ContentVersionEntity::class,
        FavoriteElementEntity::class,
        QuizSessionEntity::class,
        UserStatisticsEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun elementDao(): ElementDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun quizDao(): QuizDao

    companion object {
        const val NAME = "periodic_explorer.db"

        /**
         * A versão 1 só existiu em builds de teste da etapa 1, sem nenhuma tela que gravasse
         * dados do usuário; por isso ela pode ser recriada. A partir da versão 2, toda mudança
         * de esquema precisa de migração que preserve favoritos e estatísticas.
         */
        val DESTRUCTIVE_FROM = intArrayOf(1)
    }
}
