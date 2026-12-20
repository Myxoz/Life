package com.myxoz.life.storage.stored

import com.myxoz.life.storage.dbwrapper.state.KeyValueStoreKey
import com.myxoz.life.storage.dbwrapper.state.KeyValueStorePrefix
import com.myxoz.life.storage.dbwrapper.state.KeyValueType

sealed class QuizStored<T>(
    val key: KeyValueStoreKey<T>
) {
    companion object {
        private val keyPrefix = KeyValueStorePrefix("quiz")
    }
    object BirthdayStreak: QuizStored<Int>(keyPrefix.keyOfType("birthday_streak", KeyValueType.IntType))
}