package com.myxoz.life.lifecore.fullscreenevent

import android.net.Uri
import androidx.navigation.NavType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val FullScreenableNavType = object : NavType<FullScreenable>(
    isNullableAllowed = false
) {
    override fun put(
        bundle: android.os.Bundle,
        key: String,
        value: FullScreenable
    ) {
        bundle.putString(key, Json.encodeToString(value))
    }

    override fun get(
        bundle: android.os.Bundle,
        key: String
    ): FullScreenable? =
        bundle.getString(key)?.let {
            Json.decodeFromString<FullScreenable>(it)
        }

    override fun serializeAsValue(value: FullScreenable): String =
        Uri.encode(Json.encodeToString(value))

    override fun parseValue(value: String): FullScreenable =
        Json.decodeFromString(Uri.decode(value))
}
