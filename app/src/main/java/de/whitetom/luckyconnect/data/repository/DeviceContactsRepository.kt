package de.whitetom.luckyconnect.data.repository

import android.content.Context
import contacts.async.findWithContext
import contacts.async.groups.findWithContext
import contacts.core.Contacts
import contacts.core.util.groupMemberships
import contacts.permissions.groups.queryWithPermission
import contacts.permissions.queryWithPermission
import dagger.hilt.android.qualifiers.ApplicationContext
import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.data.model.PickableContact
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [ContactsRepository] implementation backed by the `contacts-android` library
 * (contacts.core.Contacts), which wraps the platform Contacts Provider. This is the only place
 * in the app allowed to import `contacts.core.*` / `contacts.permissions.*` types - everything
 * above this layer deals exclusively in [ContactGroup] / [PickableContact].
 */
@Singleton
class DeviceContactsRepository @Inject constructor(
    @ApplicationContext context: Context,
) : ContactsRepository {

    private val contacts: Contacts = Contacts(context)

    override suspend fun getContacts(): List<PickableContact> =
        contacts.queryWithPermission()
            .findWithContext()
            .map { contact ->
                PickableContact(
                    id = contact.id,
                    groupIds = contact.groupMemberships().mapNotNull { it.groupId }.toList(),
                )
            }

    override suspend fun getGroups(): List<ContactGroup> =
        contacts.groups().queryWithPermission()
            .findWithContext()
            .map { group -> ContactGroup(id = group.id, title = group.title) }
}
