package com.periodicexplorer.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.periodicexplorer.data.dao.ElementDao
import com.periodicexplorer.data.dao.FavoriteDao
import com.periodicexplorer.data.entities.ContentVersionEntity
import com.periodicexplorer.data.entities.ElementEntity
import com.periodicexplorer.data.entities.ElementTextEntity
import com.periodicexplorer.data.entities.FavoriteElementEntity

@Database(
    entities = [
        ElementEntity::class,
        ElementTextEntity::class,
        ContentVersionEntity::class,
        FavoriteElementEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun elementDao(): ElementDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        const val NAME = "periodic_explorer.db"
    }
}
