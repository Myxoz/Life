package com.myxoz.life.storage.dbwrapper.state

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow

class KeyValueStore private constructor(
    private val keyValuePrefs: SharedPreferences,
) {
    private val map = mutableMapOf<String, String>()
    private val persistantStateMap = mutableMapOf<String, PersistedMutableStateFlow<*>>()
    fun <T> get(key: KeyValueStoreKey<T>): T? {
        return (map[key.combined] ?: keyValuePrefs.getString(key.combined, null))?.let(key.type::decode)
    }
    fun <T> get(key: KeyValueStoreKey<T>, default: T): T {
        return get(key) ?: default
    }

    private fun <T> createPersistantMutableState(key: KeyValueStoreKey<T>, default: T) =
        PersistedMutableStateFlow(MutableStateFlow(get(key, default))) { put(key, it, false) }

    fun <T> getAsWritableMutableState(key: KeyValueStoreKey<T>, default: T): MutableStateFlow<T> =
        persistantStateMap.computeIfAbsent(key.combined) { createPersistantMutableState(key, default) } as MutableStateFlow<T>

    fun <T> put(key: KeyValueStoreKey<T>, value: T) {
        put(key, value, true)
    }

    private fun <T> writeState(key: String, value: T) {
        (persistantStateMap[key] as? PersistedMutableStateFlow<T>)?.onlySetValue(value)
    }

    private fun <T> put(key: KeyValueStoreKey<T>, value: T, writeState: Boolean) {
        val encoded = key.type.encode(value)

        map[key.combined] = encoded

        if(writeState) writeState(key.combined, value)

        keyValuePrefs.edit().putString(
            key.combined,
            encoded
        ).apply()
    }
    private fun storeMultiple(values: Map<String, PendingValue>) {
        if(values.isEmpty()) return
        map.putAll(values.map { it.key to it.value.encoded })

        keyValuePrefs.edit().apply {
            values.forEach { (key, encoded) ->
                putString(key, encoded.encoded)
            }
        }.apply()

        for((key, value) in values) {
            writeState(key, value.value)
        }
    }
    inline fun <T> map(
        key: KeyValueStoreKey<T>,
        remapping: (T?) -> T
    ) {
        put(key, remapping(get(key)))
    }
    class StoreScope(private val storage: KeyValueStore) {
        private val values = mutableMapOf<String, PendingValue>()
        fun <T> get(key: KeyValueStoreKey<T>): T? = storage.get(key)
        fun <T> set(
            key: KeyValueStoreKey<T>,
            value: T
        ) {
            values[key.combined] = PendingValue(key.type.encode(value), value)
        }
        companion object {
            fun KeyValueStore.edit(execute: StoreScope.()->Unit) {
                val scope = StoreScope(this)
                scope.execute()
                storeMultiple(scope.values)
            }
        }
    }
    private class PersistedMutableStateFlow<T>(
        private val state: MutableStateFlow<T>,
        private val persist: (T) -> Unit,
    ) : MutableStateFlow<T> by state {
        override var value: T
            get() = state.value
            set(newValue) {
                state.value = newValue
                persist(newValue)
            }

        override suspend fun emit(value: T) {
            this.value = value
        }

        override fun tryEmit(value: T): Boolean {
            this.value = value
            return true
        }

        fun onlySetValue(value: T) {
            this.value = value
        }

        override fun compareAndSet(expect: T, update: T): Boolean {
            val success = state.compareAndSet(expect, update)
            if (success) persist(update)
            return success
        }
    }
    private data class PendingValue(
        val encoded: String,
        val value: Any?
    )
    companion object {
        fun createWithContext(context: Context): KeyValueStore {
            val prefs = context.getSharedPreferences("storage", MODE_PRIVATE)

            return KeyValueStore(prefs)
        }
    }
}