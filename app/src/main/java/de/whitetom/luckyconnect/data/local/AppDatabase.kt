package de.whitetom.luckyconnect.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FavoriteGroup::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoritesDao(): FavoritesDao
}
