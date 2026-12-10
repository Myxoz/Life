package com.myxoz.life.lifeui.bars

import com.myxoz.life.storage.api.syncables.PersonSyncable
import kotlinx.coroutines.flow.Flow

interface PeopleProvider {
    val allPeopleFlow: Flow<List<PersonSyncable>>
}