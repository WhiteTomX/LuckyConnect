package de.whitetom.luckyconnect.testing

import de.whitetom.luckyconnect.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Simple in-memory test double for [FavoritesRepository]. No mocking library needed. */
class FakeFavoritesRepository(
    initialFavoriteGroupIds: List<Long> = emptyList(),
) : FavoritesRepository {

    private val favoriteGroupIds = MutableStateFlow(initialFavoriteGroupIds)

    override fun allFavoriteGroupIds(): Flow<List<Long>> = favoriteGroupIds

    override suspend fun toggleFavorite(groupId: Long) {
        favoriteGroupIds.value = if (groupId in favoriteGroupIds.value) {
            favoriteGroupIds.value - groupId
        } else {
            favoriteGroupIds.value + groupId
        }
    }
}
