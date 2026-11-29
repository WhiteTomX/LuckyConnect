package de.whitetom.luckyconnect.testing

import de.whitetom.luckyconnect.data.repository.PickHistoryRepository

/** In-memory test double for [PickHistoryRepository]; keeps picks per pool in insertion order. */
class FakePickHistoryRepository : PickHistoryRepository {

    private val picksByPool = mutableMapOf<Long, MutableList<Long>>()

    /** Snapshot of the current rotation of [poolId], oldest pick first. */
    fun picks(poolId: Long): List<Long> = picksByPool[poolId].orEmpty().toList()

    override suspend fun pickedContactIds(poolId: Long): Set<Long> = picks(poolId).toSet()

    override suspend fun lastPickedContactId(poolId: Long): Long? = picks(poolId).lastOrNull()

    override suspend fun recordPick(poolId: Long, contactId: Long) {
        val picks = picksByPool.getOrPut(poolId) { mutableListOf() }
        picks.remove(contactId)
        picks.add(contactId)
    }

    override suspend fun resetRotation(poolId: Long) {
        picksByPool.remove(poolId)
    }
}
