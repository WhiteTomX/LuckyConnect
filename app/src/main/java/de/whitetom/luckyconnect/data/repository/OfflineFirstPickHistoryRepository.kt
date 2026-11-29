package de.whitetom.luckyconnect.data.repository

import de.whitetom.luckyconnect.data.local.PickedContact
import de.whitetom.luckyconnect.data.local.PickedContactsDao
import javax.inject.Inject

/** [PickHistoryRepository] backed by the local Room database (the single source of truth). */
class OfflineFirstPickHistoryRepository @Inject constructor(
    private val pickedContactsDao: PickedContactsDao,
) : PickHistoryRepository {

    override suspend fun pickedContactIds(poolId: Long): Set<Long> =
        pickedContactsDao.getPickedContactIds(poolId).toSet()

    override suspend fun lastPickedContactId(poolId: Long): Long? =
        pickedContactsDao.getLastPickedContactId(poolId)

    override suspend fun recordPick(poolId: Long, contactId: Long) {
        pickedContactsDao.upsert(
            PickedContact(
                poolId = poolId,
                contactId = contactId,
                pickedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun resetRotation(poolId: Long) = pickedContactsDao.clearPool(poolId)
}
