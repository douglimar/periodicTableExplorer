package br.com.ddmsoftware.periodictableexplorer.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import br.com.ddmsoftware.periodictableexplorer.data.dao.ElementDao
import br.com.ddmsoftware.periodictableexplorer.data.dao.FavoriteDao
import br.com.ddmsoftware.periodictableexplorer.data.dao.QuizDao
import br.com.ddmsoftware.periodictableexplorer.data.entities.ContentVersionEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementTextEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.FavoriteElementEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.QuizSessionEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.UserStatisticsEntity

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
