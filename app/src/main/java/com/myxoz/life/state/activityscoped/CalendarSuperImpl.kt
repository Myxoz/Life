package com.myxoz.life.state.activityscoped

import android.app.PendingIntent
import android.content.Context
import com.myxoz.life.SyncEngine
import com.myxoz.life.background.autodetect.AutoDetect
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.lifecore.android.sendWithBal
import com.myxoz.life.lifecore.instantevents.InstantEventOpener
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.LocationInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CalendarSuperImpl(
    val peopleInterface: PeopleInterface,
    val context: Context,
    val settings: CompositionSettings,
    locationInterface: LocationInterface,
    val calendarInterface: CalendarInterface,
    val syncEngine: SyncEngine
): CalendarSuper(peopleInterface, locationInterface) {
    override val instantEventOpener = InstantEventOpenerImpl()

    override fun suggestResync() = syncEngine.suggestResync()
    override fun refetchAlarmClock() = calendarInterface.refetchAlarmClockTs()

    override suspend fun autoDetect() = withContext(Dispatchers.IO) {
        AutoDetect.fetchAutoDetectEvents(
            settings,
            calendarInterface,
            context,
            peopleInterface.getAllPeople()
        )
    }
    class InstantEventOpenerImpl: InstantEventOpener() {
        override fun openIntent(pendingIntent: PendingIntent) = pendingIntent.sendWithBal()
    }
}