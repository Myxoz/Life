package com.myxoz.life.alarm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.core.minus
import com.myxoz.life.lifecore.android.AlarmScheduler
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifeui.bars.LocationProvider
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.LocationInterface
import com.myxoz.life.storage.interfaces.aggregator.AlarmAggregator
import com.myxoz.life.storage.interfaces.utils.Cached.Companion.cached
import com.myxoz.life.storage.stored.AlarmSound
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.Instant

class AlarmApplicationState(
    alarmAggregator: AlarmAggregator,
    internal val alarmScheduler: AlarmScheduler,
    internal val calendarInterface: CalendarInterface,
    internal val locationInterface: LocationInterface
): ViewModel(), LocationProvider {
    internal var hasWarnedFullSound = false
    internal val nextScheduled = alarmAggregator.nextAlarmTs
    internal val timeToGetReady = alarmAggregator.timeToGetReady
    internal val alarmSound = alarmAggregator.sound
    internal val nextEvent = MutableStateFlow<SyncedEvent?>(null)
    internal suspend fun refresh(){
        // This is a bit of a Band-Aid fix, this will refresh the nextAlarmTs on screen opening,
        // this might be problematic due to snooze not notifying the viewmodel. FIXME
        nextEvent.value = calendarInterface.getNonSleepEventAfter(System.currentTimeMillis())
    }
    internal fun setAlarm(ringTimestamp: Instant, context: Context){
        val alarmTs = ringTimestamp - timeToGetReady.value
        alarmScheduler.setAlarm(alarmTs, context)
    }
    internal fun removeAlarm(context: Context) {
        alarmScheduler.resetAlarm(context)
    }
    internal fun getAllAlarmSounds(context: Context) = alarmScheduler.getSystemAlarms(context)
    internal fun setAlarmSound(it: AlarmSound) {
        alarmSound.value = it.cached
    }

    override val allLocationsFlow = locationInterface.getAllLocations().subscribeToColdFlow(viewModelScope, null)
}