package de.whitetom.luckyconnect.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PickedContactsDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: PickedContactsDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        dao = database.pickedContactsDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun picks_areScopedPerPool() = runBlocking {
        dao.upsert(PickedContact(poolId = 1L, contactId = 10L, pickedAt = 100L))
        dao.upsert(PickedContact(poolId = 2L, contactId = 20L, pickedAt = 200L))

        assertEquals(listOf(10L), dao.getPickedContactIds(1L))
        assertEquals(listOf(20L), dao.getPickedContactIds(2L))
    }

    @Test
    fun getLastPickedContactId_returnsMostRecentPickInPool() = runBlocking {
        dao.upsert(PickedContact(poolId = 1L, contactId = 10L, pickedAt = 100L))
        dao.upsert(PickedContact(poolId = 1L, contactId = 11L, pickedAt = 300L))
        dao.upsert(PickedContact(poolId = 1L, contactId = 12L, pickedAt = 200L))
        dao.upsert(PickedContact(poolId = 2L, contactId = 20L, pickedAt = 999L))

        assertEquals(11L, dao.getLastPickedContactId(1L))
        assertNull(dao.getLastPickedContactId(3L))
    }

    @Test
    fun upsert_samePoolAndContact_updatesInsteadOfDuplicating() = runBlocking {
        dao.upsert(PickedContact(poolId = 1L, contactId = 10L, pickedAt = 100L))
        dao.upsert(PickedContact(poolId = 1L, contactId = 11L, pickedAt = 200L))
        dao.upsert(PickedContact(poolId = 1L, contactId = 10L, pickedAt = 300L))

        assertEquals(setOf(10L, 11L), dao.getPickedContactIds(1L).toSet())
        assertEquals(10L, dao.getLastPickedContactId(1L))
    }

    @Test
    fun clearPool_onlyClearsThatPool() = runBlocking {
        dao.upsert(PickedContact(poolId = 1L, contactId = 10L, pickedAt = 100L))
        dao.upsert(PickedContact(poolId = 2L, contactId = 20L, pickedAt = 200L))

        dao.clearPool(1L)

        assertTrue(dao.getPickedContactIds(1L).isEmpty())
        assertEquals(listOf(20L), dao.getPickedContactIds(2L))
    }
}
