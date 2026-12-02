package com.periodicexplorer.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.periodicexplorer.data.dao.ElementDao
import com.periodicexplorer.data.dao.FavoriteDao
import com.periodicexplorer.data.dao.QuizDao
import com.periodicexplorer.data.database.AppDatabase
import com.periodicexplorer.data.repository.ElementRepositoryImpl
import com.periodicexplorer.data.repository.FavoritesRepositoryImpl
import com.periodicexplorer.data.repository.QuizRepositoryImpl
import com.periodicexplorer.data.seed.AssetSeedSource
import com.periodicexplorer.data.seed.ContentStore
import com.periodicexplorer.data.seed.RoomContentStore
import com.periodicexplorer.data.seed.SeedSource
import com.periodicexplorer.data.seed.TimeSource
import com.periodicexplorer.domain.repository.ElementRepository
import com.periodicexplorer.domain.repository.FavoritesRepository
import com.periodicexplorer.domain.repository.QuizRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .fallbackToDestructiveMigrationFrom(true, *AppDatabase.DESTRUCTIVE_FROM)
            .build()

    @Provides
    fun provideElementDao(db: AppDatabase): ElementDao = db.elementDao()

    @Provides
    fun provideFavoriteDao(db: AppDatabase): FavoriteDao = db.favoriteDao()

    @Provides
    fun provideQuizDao(db: AppDatabase): QuizDao = db.quizDao()

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("user_preferences") }

    @Provides
    fun provideTimeSource(): TimeSource = TimeSource { System.currentTimeMillis() }

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {
    @Binds
    abstract fun bindElementRepository(impl: ElementRepositoryImpl): ElementRepository

    @Binds
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository

    @Binds
    abstract fun bindQuizRepository(impl: QuizRepositoryImpl): QuizRepository

    @Binds
    abstract fun bindSeedSource(impl: AssetSeedSource): SeedSource

    @Binds
    abstract fun bindContentStore(impl: RoomContentStore): ContentStore
}
