package de.whitetom.luckyconnect.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface PickedContactsDao {
    @Query("SELECT contactId FROM picked_contacts WHERE poolId = :poolId")
    suspend fun getPickedContactIds(poolId: Long): List<Long>

    @Query(
        "SELECT contactId FROM picked_contacts WHERE poolId = :poolId " +
            "ORDER BY pickedAt DESC LIMIT 1",
    )
    suspend fun getLastPickedContactId(poolId: Long): Long?

    @Upsert
    suspend fun upsert(pickedContact: PickedContact)

    @Query("DELETE FROM picked_contacts WHERE poolId = :poolId")
    suspend fun clearPool(poolId: Long)
}
