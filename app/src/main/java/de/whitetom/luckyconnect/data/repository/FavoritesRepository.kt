package de.whitetom.luckyconnect.data.repository

import kotlinx.coroutines.flow.Flow

/**
 * Manages which contact groups the user has marked as favorites.
 */
interface FavoritesRepository {

    /** Stream of group ids the user has marked as favorite. */
    fun allFavoriteGroupIds(): Flow<List<Long>>

    /** Adds [groupId] as a favorite if it isn't one, or removes it if it already is. */
    suspend fun toggleFavorite(groupId: Long)
}
