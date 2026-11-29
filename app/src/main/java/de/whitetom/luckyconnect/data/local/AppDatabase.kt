package de.whitetom.luckyconnect.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FavoriteGroup::class, PickedContact::class],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoritesDao(): FavoritesDao
    abstract fun pickedContactsDao(): PickedContactsDao

    companion object {
        /** v1 -> v2: adds the `picked_contacts` table for the no-repeat rotation. Favorites are untouched. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `picked_contacts` (" +
                        "`poolId` INTEGER NOT NULL, " +
                        "`contactId` INTEGER NOT NULL, " +
                        "`pickedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`poolId`, `contactId`))",
                )
            }
        }

        /** All migrations, in order. Registered on the database builder in DatabaseModule. */
        val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)
    }
}
