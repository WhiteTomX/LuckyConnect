package de.whitetom.luckyconnect.repository

import de.whitetom.luckyconnect.database.AppDatabase
import de.whitetom.luckyconnect.database.FavoriteGroup
import kotlinx.coroutines.flow.Flow

class FavoritesRepository(database: AppDatabase) {
    private val favoritesDao = database.favoritesDao()

    val allFavorites: Flow<List<FavoriteGroup>> = favoritesDao.getAllFavorites()
    val allFavoriteGroupIds: Flow<List<Long>> = favoritesDao.getAllFavoriteGroupIds()

    suspend fun addFavorite(groupId: Long) {
        favoritesDao.addFavorite(FavoriteGroup(groupId))
    }

    suspend fun removeFavorite(groupId: Long) {
        val favorite = favoritesDao.getFavorite(groupId)
        if (favorite != null) {
            favoritesDao.removeFavorite(favorite)
        }
    }

    suspend fun isFavorite(groupId: Long): Boolean {
        return favoritesDao.getFavorite(groupId) != null
    }
}
