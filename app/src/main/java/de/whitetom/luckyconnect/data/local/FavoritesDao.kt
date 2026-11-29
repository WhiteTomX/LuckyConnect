package de.whitetom.luckyconnect.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritesDao {
    @Query("SELECT * FROM favorite_groups")
    fun getAllFavorites(): Flow<List<FavoriteGroup>>

    @Query("SELECT * FROM favorite_groups WHERE groupId = :groupId")
    suspend fun getFavorite(groupId: Long): FavoriteGroup?

    @Insert
    suspend fun addFavorite(favorite: FavoriteGroup)

    @Delete
    suspend fun removeFavorite(favorite: FavoriteGroup)

    @Query("SELECT groupId FROM favorite_groups")
    fun getAllFavoriteGroupIds(): Flow<List<Long>>
}
