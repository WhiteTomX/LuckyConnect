package de.whitetom.luckyconnect.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.whitetom.luckyconnect.data.repository.ContactsRepository
import de.whitetom.luckyconnect.data.repository.DeviceContactsRepository
import de.whitetom.luckyconnect.data.repository.FavoritesRepository
import de.whitetom.luckyconnect.data.repository.OfflineFirstFavoritesRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(
        impl: OfflineFirstFavoritesRepository,
    ): FavoritesRepository

    @Binds
    @Singleton
    abstract fun bindContactsRepository(
        impl: DeviceContactsRepository,
    ): ContactsRepository
}
