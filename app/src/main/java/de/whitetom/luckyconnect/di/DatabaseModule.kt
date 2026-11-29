package de.whitetom.luckyconnect.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import de.whitetom.luckyconnect.data.local.AppDatabase
import de.whitetom.luckyconnect.data.local.FavoritesDao
import de.whitetom.luckyconnect.data.local.PickedContactsDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "luckyconnect_database",
        )
            .addMigrations(*AppDatabase.ALL_MIGRATIONS)
            .build()

    @Provides
    fun provideFavoritesDao(database: AppDatabase): FavoritesDao = database.favoritesDao()

    @Provides
    fun providePickedContactsDao(database: AppDatabase): PickedContactsDao =
        database.pickedContactsDao()
}
