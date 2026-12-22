package com.myxoz.life.lifecore

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import com.myxoz.life.storage.api.syncables.LocationSyncable

object GMaps {
    fun formatGoogleMapsAdress(location: LocationSyncable) = buildString {
        if (location.street != null) append(location.street)
        if (location.number != null) append(" ${location.number}")
        if (location.city != null) append(", ${location.city}")
        append(", ${location.country}")
    }
    fun openInGoogleMaps(context: Context, location: LocationSyncable) = openInGoogleMaps(
        context,
        formatGoogleMapsAdress(location),
        location.lat,
        location.longitude,
        location.name
    )

    fun openInGoogleMaps(
        context: Context,
        address: String? = null,
        lat: Double? = null,
        lon: Double? = null,
        label: String = ""
    ) {
        val uri = when {
            lat != null && lon != null ->
                "geo:$lat,$lon?q=$lat,$lon($label)".toUri()

            address != null ->
                "geo:0,0?q=${Uri.encode(address)}".toUri()

            else -> return
        }

        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        intent.setPackage("com.google.android.apps.maps")
        context.startActivity(intent)
    }

    fun openRouteInGoogleMaps(
        context: Context,
        from: LocationSyncable?,
        to: LocationSyncable?,
        mode: String = "transit" // can be "driving", "walking", "transit", "bicycling"
    ) {
        val origin = if(from != null) "${from.lat},${from.longitude}" else null

        val destination = if(to != null) "${to.lat},${to.longitude}" else null

        val uri = buildString {
            append("https://www.google.com/maps/dir/?api=1")
            if(origin != null) append("&origin=$origin")
            if(destination != null) append("&destination=$destination")
            append("&travelmode=$mode")
        }.toUri()

        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        intent.setPackage("com.google.android.apps.maps")
        context.startActivity(intent)
    }
}