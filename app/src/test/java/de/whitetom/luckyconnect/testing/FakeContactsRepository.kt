package de.whitetom.luckyconnect.testing

import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.data.model.PickableContact
import de.whitetom.luckyconnect.data.repository.ContactsRepository

/** Simple test double for [ContactsRepository] backed by fixture data instead of the device provider. */
class FakeContactsRepository(
    private val contacts: List<PickableContact> = emptyList(),
    private val groups: List<ContactGroup> = emptyList(),
) : ContactsRepository {

    override suspend fun getContacts(): List<PickableContact> = contacts

    override suspend fun getGroups(): List<ContactGroup> = groups
}
