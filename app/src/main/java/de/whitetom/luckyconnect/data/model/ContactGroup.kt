package de.whitetom.luckyconnect.data.model

/**
 * Plain domain model for a device contact group. Keeps `contacts.core.entities.Group` (a
 * third-party vendor type) out of the ViewModel and UI layers.
 */
data class ContactGroup(
    val id: Long,
    val title: String,
)
