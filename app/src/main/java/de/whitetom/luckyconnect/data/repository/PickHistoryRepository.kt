package de.whitetom.luckyconnect.data.repository

/**
 * Remembers which contacts were already picked in each pool's no-repeat rotation. A pool is a
 * contact group (poolId = group id) or "All Contacts" ([ALL_CONTACTS_POOL_ID]). Rotations are
 * strictly per pool: picks in one group never affect another group's rotation.
 */
interface PickHistoryRepository {

    /** Ids of contacts already picked in the current rotation of [poolId]. */
    suspend fun pickedContactIds(poolId: Long): Set<Long>

    /** The most recently picked contact in [poolId]'s current rotation, or null if none. */
    suspend fun lastPickedContactId(poolId: Long): Long?

    /** Marks [contactId] as picked in [poolId]'s rotation. */
    suspend fun recordPick(poolId: Long, contactId: Long)

    /** Starts a fresh rotation for [poolId] only. */
    suspend fun resetRotation(poolId: Long)

    companion object {
        /** Contacts Provider group ids are always positive, so -1 can't clash with a real group. */
        const val ALL_CONTACTS_POOL_ID = -1L
    }
}
