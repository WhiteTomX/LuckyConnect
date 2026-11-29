package de.whitetom.luckyconnect.data.repository

import de.whitetom.luckyconnect.data.local.FavoriteGroup
import de.whitetom.luckyconnect.data.local.FavoritesDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * [FavoritesRepository] backed by the local Room database. There is no remote backend for
 * favorites, so the local database is simply the single source of truth (not "offline-first"
 * syncing with a server, since there is no server).
 */
class OfflineFirstFavoritesRepository @Inject constructor(
    private val favoritesDao: FavoritesDao,
) : FavoritesRepository {

    override fun allFavoriteGroupIds(): Flow<List<Long>> = favoritesDao.getAllFavoriteGroupIds()

    override suspend fun toggleFavorite(groupId: Long) {
        val existingFavorite = favoritesDao.getFavorite(groupId)
        if (existingFavorite != null) {
            favoritesDao.removeFavorite(existingFavorite)
        } else {
            favoritesDao.addFavorite(FavoriteGroup(groupId))
        }
    }
}
