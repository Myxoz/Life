package com.myxoz.life.person

import android.content.Context
import com.myxoz.life.person.contactslist.AnyContact
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DeviceContactRepo(
    private val context: Context,
    private val appScope: CoroutineScope
) {
    private val _savedInContacts = mutableMapOf<String, MutableStateFlow<Boolean>>()
    private val _allSortedContacts = MutableStateFlow<List<AnyContact.SavedContact>>(listOf())
    internal val allSortedContacts: StateFlow<List<AnyContact.SavedContact>> = _allSortedContacts

    internal suspend fun updateIsSavedInContacts(phone: String): Boolean {
        val isInContacts = withContext(Dispatchers.IO) {
            AndroidContacts.contactExists(context, phone)
        }
        if(isInContacts != _savedInContacts[phone]?.value) {
            _savedInContacts[phone]?.value = isInContacts
        }
        return isInContacts
    }
    internal fun isSavedInContacts(phoneNumber: String): StateFlow<Boolean> {
        appScope.launch {
            withContext(Dispatchers.IO) {
                updateIsSavedInContacts(phoneNumber)
            }
        }
        return _savedInContacts.computeIfAbsent(phoneNumber) {
            MutableStateFlow(AndroidContacts.contactExists(context, phoneNumber))
        }
    }
    internal suspend fun isSavedInContactsNOW(phone: String) = updateIsSavedInContacts(phone)
    internal fun refetchDeviceContacts() {
        appScope.launch {
            withContext(Dispatchers.IO) {
                val savedContacts = AndroidContacts.getAllContacts(context)
                _allSortedContacts.value = savedContacts.sortedBy { it.name }
                _savedInContacts.forEach { (number, flow) ->
                    _savedInContacts.getOrPut(number) { MutableStateFlow(true) }.value = true
                }
            }
        }
    }
}