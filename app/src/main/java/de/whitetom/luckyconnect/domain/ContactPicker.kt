package de.whitetom.luckyconnect.domain

import de.whitetom.luckyconnect.data.model.PickableContact
import javax.inject.Inject
import kotlin.random.Random

/**
 * Pure selection algorithm, free of any storage or Android dependencies so it can be unit tested
 * deterministically with a seeded/fake [Random].
 */
class ContactPicker(private val random: Random) {

    @Inject
    constructor() : this(Random.Default)

    /** Result of a no-repeat pick. */
    data class Pick(
        val contact: PickableContact,
        /**
         * true if every candidate had already been picked, so the pool's rotation must be
         * cleared before recording [contact] as the first pick of a new rotation.
         */
        val rotationReset: Boolean,
    )

    /** Pure random: every candidate is equally likely, regardless of history. */
    fun pickRandom(candidates: List<PickableContact>): PickableContact? =
        if (candidates.isEmpty()) null else candidates.random(random)

    /**
     * No-repeat rotation: picks uniformly among candidates not in [alreadyPickedIds]. Once every
     * candidate has been picked, a new rotation starts; in that case [lastPickedId] is excluded
     * (when there's more than one candidate) so the last contact of the old rotation is never
     * immediately repeated as the first one of the new rotation.
     *
     * Ids in [alreadyPickedIds] that are no longer among [candidates] (e.g. a contact was deleted
     * or removed from the group) are simply ignored.
     */
    fun pickWithoutRepeats(
        candidates: List<PickableContact>,
        alreadyPickedIds: Set<Long>,
        lastPickedId: Long?,
    ): Pick? {
        if (candidates.isEmpty()) return null

        val notYetPicked = candidates.filter { it.id !in alreadyPickedIds }
        if (notYetPicked.isNotEmpty()) {
            return Pick(contact = notYetPicked.random(random), rotationReset = false)
        }

        val freshRotation = if (candidates.size > 1) {
            candidates.filter { it.id != lastPickedId }.ifEmpty { candidates }
        } else {
            candidates
        }
        return Pick(contact = freshRotation.random(random), rotationReset = true)
    }
}
