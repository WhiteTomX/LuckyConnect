package de.whitetom.luckyconnect.data.local

import androidx.room.Entity

/**
 * Records that [contactId] has already been picked in the no-repeat rotation of [poolId].
 *
 * A pool is the set of contacts a pick is drawn from: a contact group (poolId = group id) or
 * "All Contacts" (a reserved sentinel id, see `PickHistoryRepository.ALL_CONTACTS_POOL_ID`).
 * Rotations are tracked per pool so picking from one group never uses up contacts in another
 * group's rotation.
 */
@Entity(
    tableName = "picked_contacts",
    primaryKeys = ["poolId", "contactId"],
)
data class PickedContact(
    val poolId: Long,
    val contactId: Long,
    /** Epoch millis of the pick; used to find the most recent pick when a rotation resets. */
    val pickedAt: Long,
)
