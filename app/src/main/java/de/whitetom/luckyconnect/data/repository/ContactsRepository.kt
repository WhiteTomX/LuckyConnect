package de.whitetom.luckyconnect.data.repository

import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.data.model.PickableContact

/**
 * Reads contacts and groups off the device. The Android Contacts Provider *is* the backend here
 * - there's no remote service to sync with - so a simple one-shot suspend load is pragmatic; it
 * mirrors what the previous ad hoc implementation already did, just behind an interface so the
 * vendor `contacts.core.*` types never leak into the ViewModel or UI.
 */
interface ContactsRepository {
    suspend fun getContacts(): List<PickableContact>
    suspend fun getGroups(): List<ContactGroup>
}
