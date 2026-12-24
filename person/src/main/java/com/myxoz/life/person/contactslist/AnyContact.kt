package com.myxoz.life.person.contactslist

import com.myxoz.life.core.filteredWith
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting.Companion.orderedSocialEventPlatforms
import com.myxoz.life.storage.api.syncables.PersonSyncable
import com.myxoz.life.storage.api.syncables.additionals.PersonSyncablePlatform

internal sealed class AnyContact {
    abstract val name: String
    abstract val fullName: String?
    abstract val number: String?
    abstract val socials: Set<PersonSyncablePlatform>
    abstract val identifier: String
    fun orderedSocialEventPlatforms() = socials.orderedSocialEventPlatforms()
    class LifePerson(val personSyncable: PersonSyncable): AnyContact() {
        override val name = personSyncable.name
        override val number = personSyncable.phoneNumber
        override val socials = personSyncable.socials
        override val fullName = personSyncable.fullName
        override val identifier = "life${personSyncable.id}"
    }
    class SavedContact(override val name: String, override val number: String, override val socials: Set<PersonSyncablePlatform>): AnyContact() {
        override val fullName = null
        override val identifier = "number$number"
    }
    companion object {
        fun <T: AnyContact> List<T>.contactSearch(search: String) = filteredWith(search, { it.fullName ?: "" }) { it.name }
    }
}