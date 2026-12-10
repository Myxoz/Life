package com.myxoz.life.presentation

import com.myxoz.life.storage.api.syncables.LocationSyncable
import kotlin.math.abs

object LocationFormatting {
    fun formatAddress(location: LocationSyncable, stripCountry: Boolean = false) = buildString {
        if (location.street != null) append(location.street)
        if (location.number != null) append(" ${location.number}")
        if (location.city != null) append(", ${location.city}")
        if (!stripCountry) append(", ${location.country}")
    }

    fun toCoords(location: LocationSyncable): String {
        return "%.6f, %.6f".format(location.lat, location.longitude)
    }

    fun toDisplayableCoords(location: LocationSyncable) = "${toCoords(location)} (${coordsToDMS(location.lat, location.longitude)})"

    fun toDMS(coordinate: Double, isLat: Boolean): String {
        val abs = abs(coordinate)
        val degrees = abs.toInt()
        val minutesFloat = (abs - degrees) * 60
        val minutes = minutesFloat.toInt()
        val seconds = (minutesFloat - minutes) * 60
        val hemisphere = when {
            isLat && coordinate >= 0 -> "N"
            isLat && coordinate < 0 -> "S"
            !isLat && coordinate >= 0 -> "E"
            else -> "W"
        }
        return "%d°%d'%1.1f\"%s".format(degrees, minutes, seconds, hemisphere)
    }

    fun coordsToDMS(lat: Double, longitude: Double): String {
        val latDMS = toDMS(lat, true)
        val lonDMS = toDMS(longitude, false)
        return "$latDMS, $lonDMS"
    }

}