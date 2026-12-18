package com.myxoz.life.storage.stored

import com.myxoz.life.storage.dbwrapper.state.KeyValueStoreKey
import com.myxoz.life.storage.dbwrapper.state.KeyValueStorePrefix
import com.myxoz.life.storage.dbwrapper.state.KeyValueType

sealed class TransactionStored<T>(
    val key: KeyValueStoreKey<T>
) {
    companion object {
        private val keyPrefix = KeyValueStorePrefix("transactions")
    }
    object ShowBalance: TransactionStored<Boolean>(keyPrefix.keyOfType("show_balance", KeyValueType.BooleanType))
}