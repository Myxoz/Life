package com.myxoz.life.person.contactslist

import android.annotation.SuppressLint
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.core.def
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.flows.StateFlowCache
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.navigation.LocalNavigationProvider
import com.myxoz.life.lifeui.navresultregistry.NavResultRegistry
import com.myxoz.life.person.DeviceContactRepo
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting
import com.myxoz.life.storage.api.extensions.FavoriteContactsExtendable
import com.myxoz.life.storage.api.syncables.ExtensionSyncable
import com.myxoz.life.storage.api.syncables.PersonSyncable
import com.myxoz.life.storage.api.syncables.additionals.PersonSyncablePlatform
import com.myxoz.life.storage.interfaces.ExtensionInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class ContactsApplicationState(
    navResultRegistry: NavResultRegistry,
    internal val platformOpener: SocialEventPlatformFormatting.PlatformOpener,
    internal val peopleInterface: PeopleInterface,
    internal val extensionInterface: ExtensionInterface,
    @SuppressLint("StaticFieldLeak") private val context: Context
): ViewModel() {
    internal val deviceContactRepo = DeviceContactRepo(context, viewModelScope)
    internal val lifeContacts = peopleInterface.getAllPeople()
        .map{ people -> people.map { AnyContact.LifePerson(it) } }
        .subscribeToColdFlow(viewModelScope, listOf())
    internal val selectPersonCallback = navResultRegistry.consume<PersonSyncable>()
    internal val allSortedDeviceContacts = deviceContactRepo.allSortedContacts
    /** Call only from Dispatcher.IO else massive lag spikes, fetches all device contacts and udpates old ones */
    internal fun requestRefetchDeviceContacts() = deviceContactRepo.refetchDeviceContacts()
    internal var showIcons = MutableStateFlow(false)
    internal suspend fun createNewContact(name: String, socials: Set<PersonSyncablePlatform>, number: String?) =
        peopleInterface.createContact(name, socials, number)

    internal suspend fun addPersonToFavoriteContacts(person: PersonSyncable) {
        extensionInterface.updateAndSyncWith(ExtensionSyncable.ExtensionSyncableType.FavoriteContacts) { old ->
            FavoriteContactsExtendable(old.value?.ids.def(setOf()) + person.id)
        }
    }
    internal suspend fun removePersonFromFavoriteContacts(person: PersonSyncable) {
        extensionInterface.updateAndSyncWith(ExtensionSyncable.ExtensionSyncableType.FavoriteContacts) { old ->
            FavoriteContactsExtendable(old.value?.ids.def(setOf()) - person.id)
        }
    }
    internal val favoritePeople = extensionInterface
        .flowFor(ExtensionSyncable.ExtensionSyncableType.FavoriteContacts)
        .map { it?.value?.ids ?: listOf() }
        .subscribeToColdFlow(viewModelScope, listOf())

    internal fun clickedOn(contact: AnyContact, nav: LocalNavigationProvider) {
        when(contact) {
            is AnyContact.LifePerson -> {
                if(selectPersonCallback != null) {
                    selectPersonCallback.callback(contact.personSyncable)
                    return
                }
                nav.navigate(NavPath.Menu.Contacts.SpecificPerson.FullScreen(contact.personSyncable.id))
            }
            is AnyContact.SavedContact -> {
                // Open existing contact by number
                val phoneNumber = contact.number
                val uri = Uri.withAppendedPath(
                    ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                    Uri.encode(phoneNumber)
                )
                val cursor = context.contentResolver.query(
                    uri,
                    arrayOf(ContactsContract.PhoneLookup._ID),
                    null, null, null
                )
                if (cursor != null && cursor.moveToFirst()) {
                    val contactId = cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                            ContactsContract.PhoneLookup._ID
                        )
                    )
                    cursor.close()
                    val contactUri = ContentUris.withAppendedId(
                        ContactsContract.Contacts.CONTENT_URI,
                        contactId
                    )
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.setData(contactUri)
                    context.startActivity(intent)
                }
            }
        }
    }

    private val favoriteCache = StateFlowCache<Long, Boolean?>{ personId ->
        favoritePeople.map { it.contains(personId) }.subscribeToColdFlow(viewModelScope, null)
    }
    internal fun isFavorite(id: Long) = favoriteCache.get(id)
    internal companion object {
        const val ANYCHAR = '*'
        val letterRenderOrder = arrayOf(ANYCHAR, 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z')
    }
}