package com.myxoz.life.storage.interfaces

import android.content.Context
import android.graphics.Bitmap
import com.myxoz.life.storage.api.API
import com.myxoz.life.storage.api.helper.SyncHelper
import com.myxoz.life.storage.api.helper.SyncHelper.Companion.saveAndRequestSync
import com.myxoz.life.storage.api.syncables.PersonSyncable
import com.myxoz.life.storage.api.syncables.ProfilePictureSyncable
import com.myxoz.life.storage.api.syncables.ProfilePictureSyncable.Companion.loadBase64ByPerson
import com.myxoz.life.storage.api.syncables.additionals.PersonSyncablePlatform
import com.myxoz.life.storage.caches.PerformantCache
import com.myxoz.life.storage.convertion.SyncableFromEntity.fromEntity
import com.myxoz.life.storage.dbwrapper.people.PersonEntity
import com.myxoz.life.storage.dbwrapper.people.ReadPeopleDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

class PeopleInterface internal constructor(
    private val readPeopleDao: ReadPeopleDao,
    private val context: Context,
    private val appScope: CoroutineScope,
    private val syncHelper: SyncHelper,
) {
    private var requestedAllPeople = false
    private val _cachedPeople = PerformantCache<Long, PersonSyncable>(
        appScope,
        { id ->
            readPeopleDao.getPersonById(id)
                .let { entity ->
                    if(entity == null && id != ME_ID)
                        throw Error("Tried to get PersonSyncable for an id, not present in db. This behaviour is unsupported, please review getId-Code. Tried to fetch: $id")
                    entity ?: PersonEntity(ME_ID, "Ich", null, null, null, null, null)
                }
                .fromEntity(readPeopleDao)
        },
    )
    val meFlow = _cachedPeople.flowByKey(ME_ID)
    fun getPerson(personId: Long) = _cachedPeople.flowByKey(personId)
    fun getPeople(personIds: Set<Long>) = _cachedPeople.flowsByKey(personIds)
    private val _pps = PerformantCache<Long, ProfilePictureSyncable>(appScope) { id ->
        val pp = readPeopleDao.getPPById(id)
        ProfilePictureSyncable(id, if(pp != null && pp.hasPP) loadBase64ByPerson(context, id) else null)
    }

    fun updatePP(new: ProfilePictureSyncable) = _pps.overwrite(new.id, new)
    suspend fun updatePP(personId: Long, newProfilePicture: Bitmap) {
        val new = ProfilePictureSyncable(personId, ProfilePictureSyncable.bitmapToBase64(newProfilePicture))
        new.saveAndRequestSync(syncHelper)
        _pps.overwrite(personId, new)
    }
    fun getProfilePicture(id: Long) = _pps.flowByKey(id)
    fun updateCache(person: PersonSyncable) {
        _cachedPeople.overwrite(person.id, person)
    }
    suspend fun createContact(name: String, socials: Set<PersonSyncablePlatform>, number: String?) {
        val person = PersonSyncable(
            API.generateId(),
            name,
            null,
            number,
            null,
            null,
            null,
            socials
        )
        person.saveAndRequestSync(syncHelper)
        updateCache(person)
    }
    suspend fun updatePerson(
        person: PersonSyncable, name: String, fullName: String?, phoneNumber: String?, iban: String?,
        home: Long?, birthday: LocalDate?, socials: Set<PersonSyncablePlatform>
    ) {
        val editedPerson = person.copy(
            id = person.id,
            name = name,
            fullName = fullName,
            phoneNumber = phoneNumber,
            iban = iban,
            home = home,
            birthday = birthday,
            socials = socials
        )
        editedPerson.saveAndRequestSync(syncHelper)
        updateCache(editedPerson)
    }
    fun getAllPeople(): Flow<List<PersonSyncable>> {
        requireAllPeople()
        return _cachedPeople.allValuesFlow
    }
    fun getPeopleWithBirthdayAt(date: LocalDate) = _cachedPeople.allValuesFlow.map { people ->
        people.filter { person ->
            if(person.birthday == null) return@filter false
            val birthday = person.birthday
            // Maybe check for 29.2 here, optional, it is not wrong currently
            return@filter birthday.dayOfMonth == date.dayOfMonth &&
                    birthday.monthValue == date.monthValue &&
                    date >= birthday
        }
    }
    fun requireAllPeople(){
        if(requestedAllPeople) return
        requestedAllPeople = true
        // We mark this before loading to avoid race conditions
        appScope.launch {
            _cachedPeople.overwriteAll(
                readPeopleDao.getAllPeople().map {
                    it.id to it.fromEntity(readPeopleDao)
                }
            )
        }
    }
    fun getCachedPeopleById(ids: List<Long>) = ids.mapNotNull { _cachedPeople.getCached(it) }
    companion object {
        const val ME_ID = 1L
    }
}