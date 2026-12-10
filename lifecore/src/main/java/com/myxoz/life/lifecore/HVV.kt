package com.myxoz.life.lifecore

import android.content.Context
import com.myxoz.life.core.toLocalDate
import com.myxoz.life.lifecore.android.openLink
import com.myxoz.life.storage.api.syncables.LocationSyncable
import com.myxoz.life.storage.events.additionals.EventTime
import java.time.Instant
import java.time.ZoneId

object HVV {
    fun openHVV(context: Context, from: LocationSyncable?, to: LocationSyncable?, eventTime: EventTime, timeIsDeparture: Boolean) {
        val choosenTime = if(timeIsDeparture) eventTime.start else eventTime.end
        val now = Instant.now()
        openLink(
            context, constructLink(
                from,
                to,
                if(choosenTime > now) choosenTime else now,
                timeIsDeparture
            )
        )
    }
    fun constructLink(from: LocationSyncable?, to: LocationSyncable?, departureOrArrivial: Instant? = null, timeIsDeparture: Boolean): String {
        val zone = ZoneId.systemDefault()
        val startDate = departureOrArrivial?.toLocalDate(zone)
        val zonedDateTime = departureOrArrivial?.atZone(zone)
        return buildString {
            append("https://geofox.hvv.de/websearch/en/connections-mobile?execute=true&")
            if (from != null) append("start=${from.toHVVAddress()}&startCity=${from.city}&startType=COORDINATE&startX=${from.longitude}&startY=${from.lat}&")
            if (to != null) append("destination=${to.toHVVAddress()}&destinationCity=${to.city}&destinationType=COORDINATE&destinationX=${to.longitude}&destinationY=${to.lat}")
            append("&timeIsDeparture=${if(timeIsDeparture) "1" else "0"}")
            if (departureOrArrivial != null && startDate != null && zonedDateTime != null) append("&date=${startDate.dayOfMonth}.${startDate.monthValue}.${startDate.year}&time=${zonedDateTime.hour}%3A${zonedDateTime.minute}")
        }
    }

    private fun LocationSyncable.toHVVAddress(): String = buildString {
        if (street != null) append(street)
        if (number != null) append(" $number")
        if (city != null) append(", $city")
    }
}