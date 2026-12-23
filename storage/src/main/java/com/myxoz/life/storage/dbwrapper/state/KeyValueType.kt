package com.myxoz.life.storage.dbwrapper.state

import com.myxoz.life.storage.api.LifeJSONArray
import com.myxoz.life.storage.api.LifeJSONObject
import com.myxoz.life.storage.interfaces.utils.Cached
import java.time.Instant
import java.time.LocalDate
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

internal sealed interface KeyValueType<T> {
    fun decode(value: String): T?
    fun encode(value: T): String

    object StringType: KeyValueType<String> {
        override fun decode(value: String): String = value
        override fun encode(value: String): String = value
    }

    object IntType: KeyValueType<Int> {
        override fun decode(value: String): Int? = value.toIntOrNull()
        override fun encode(value: Int): String = value.toString()
    }

    object DoubleType: KeyValueType<Double> {
        override fun decode(value: String): Double? = value.toDoubleOrNull()
        override fun encode(value: Double): String = value.toString()
    }

    object DurationType: KeyValueType<Duration> {
        override fun decode(value: String): Duration? = value.toLongOrNull()?.nanoseconds
        override fun encode(value: Duration): String = value.inWholeNanoseconds.toString()
    }

    object LongType: KeyValueType<Long> {
        override fun decode(value: String): Long? = value.toLongOrNull()
        override fun encode(value: Long): String = value.toString()
    }

    object InstantType: KeyValueType<Instant> {
        override fun decode(value: String): Instant? = value.toLongOrNull()?.let { Instant.ofEpochMilli(it) }
        override fun encode(value: Instant): String = value.toEpochMilli().toString()
    }

    class Nullable<I: Any, K: KeyValueType<I>>(val key: K): KeyValueType<Cached<I>> {
        override fun decode(value: String): Cached<I>? {
            val parsedJson = LifeJSONObject.safeFrom(value) ?: return null // Json cannot be parsed
            val jsonValue = parsedJson.getStringOrNull("value") ?: return Cached.Null // Explicitly no value
            return Cached.Value(key.decode(jsonValue) ?: return null) // Cannot parse saved json to type
        }
        override fun encode(value: Cached<I>): String = when(value) {
            is Cached.Value -> LifeJSONObject().put("value", key.encode(value.content))
            is Cached.Null -> LifeJSONObject()
        }.asString()
    }

    object LocalDateType: KeyValueType<LocalDate> {
        override fun decode(value: String): LocalDate? = value.toLongOrNull()?.let { LocalDate.ofEpochDay(it) }
        override fun encode(value: LocalDate): String = value.toEpochDay().toString()
    }

    object BooleanType: KeyValueType<Boolean> {
        override fun decode(value: String): Boolean? = when (value) {
            "true" -> true
            "false" -> false
            else -> null
        }
        override fun encode(value: Boolean): String = value.toString()
    }

    object StringListType: KeyValueType<List<String>> {
        override fun decode(value: String): List<String>? =
            LifeJSONArray.safeFrom(value)?.mapIndexed { getString(it) }
        override fun encode(value: List<String>): String = LifeJSONArray.fromStrings(value).asString()
    }

    object JSONObjectType: KeyValueType<LifeJSONObject> {
        override fun decode(value: String): LifeJSONObject? = LifeJSONObject.safeFrom(value)
        override fun encode(value: LifeJSONObject): String = value.asString()
    }
    abstract class MappedValueType<T>: KeyValueType<T> {
        abstract fun decodeToType(json: LifeJSONObject): T?
        abstract fun encodeToJSON(value: T): LifeJSONObject
        final override fun decode(value: String): T? = decodeToType(LifeJSONObject.safeFrom(value) ?: return null)
        final override fun encode(value: T): String = encodeToJSON(value).asString()
    }
}
