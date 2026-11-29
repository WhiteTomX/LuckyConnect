package de.whitetom.luckyconnect.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoritesDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: FavoritesDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        dao = database.favoritesDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun addFavorite_showsUpInAllFavoriteGroupIds() = runBlocking {
        dao.addFavorite(FavoriteGroup(groupId = 42L))

        val ids = dao.getAllFavoriteGroupIds().first()

        assertEquals(listOf(42L), ids)
    }

    @Test
    fun getFavorite_returnsNullWhenNotFavorited() = runBlocking {
        assertNull(dao.getFavorite(99L))
    }

    @Test
    fun removeFavorite_removesPreviouslyAddedFavorite() = runBlocking {
        val favorite = FavoriteGroup(groupId = 7L)
        dao.addFavorite(favorite)
        assertTrue(dao.getAllFavoriteGroupIds().first().contains(7L))

        dao.removeFavorite(favorite)

        assertNull(dao.getFavorite(7L))
        assertTrue(dao.getAllFavoriteGroupIds().first().isEmpty())
    }
}
