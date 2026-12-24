package com.myxoz.life.person.displayperson

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.myxoz.life.storage.api.syncables.PersonSyncable
import com.myxoz.life.storage.api.syncables.additionals.PersonSyncablePlatform
import java.time.LocalDate

internal sealed interface DisplayPerson {
    val name: String
    val fullName: String?
    val phoneNumber: String?
    val home: Long?
    val birthday: LocalDate?
    val iban: String?
    val socials: Set<PersonSyncablePlatform>
    class EditingPerson(val backingPerson: PersonSyncable): DisplayPerson {
        override var name by mutableStateOf(backingPerson.name)
        override var fullName by mutableStateOf(backingPerson.fullName)
        override var phoneNumber by mutableStateOf(backingPerson.phoneNumber)
        override var home by mutableStateOf(backingPerson.home)
        override var birthday by mutableStateOf(backingPerson.birthday)
        override var iban by mutableStateOf(backingPerson.iban)
        override var socials by mutableStateOf(setOf<PersonSyncablePlatform>())
    }
    class UnediablePerson(val backingPerson: PersonSyncable): DisplayPerson {
        override val name = backingPerson.name
        override val fullName = backingPerson.fullName
        override val phoneNumber = backingPerson.phoneNumber
        override val home = backingPerson.home
        override val birthday = backingPerson.birthday
        override val iban = backingPerson.iban
        override val socials = backingPerson.socials
    }
}