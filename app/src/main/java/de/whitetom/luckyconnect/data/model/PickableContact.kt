package de.whitetom.luckyconnect.data.model

/**
 * Plain domain model for a device contact that can be randomly picked. Keeps
 * `contacts.core.entities.Contact` (a third-party vendor type) out of the ViewModel and UI
 * layers. Only carries the data the app actually needs: an id to open the contact, and the
 * group ids it belongs to so it can be filtered by group.
 */
data class PickableContact(
    val id: Long,
    val groupIds: List<Long>,
)
