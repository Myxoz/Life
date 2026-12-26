package com.myxoz.life.state.activityscoped

import com.myxoz.life.calendar.feed.CalendarFeedApplicationState
import com.myxoz.life.lifecore.android.ScreenTimeCollector
import com.myxoz.life.lifecore.instantevents.InstantEventOpener
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.storage.api.API
import com.myxoz.life.storage.dbwrapper.state.KeyValueStore
import com.myxoz.life.storage.interfaces.BankingInterface
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.CommitsInterface
import com.myxoz.life.storage.interfaces.DaySummaryInterface
import com.myxoz.life.storage.interfaces.ExtensionInterface
import com.myxoz.life.storage.interfaces.LocationInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.interfaces.StepInterface
import com.myxoz.life.storage.interfaces.TodoInterface
import com.myxoz.life.storage.interfaces.aggregator.AlarmAggregator
import kotlinx.coroutines.flow.StateFlow

class CalendarFeedApplicationStateImpl(
    store: KeyValueStore,
    screenTimeCollector: ScreenTimeCollector,
    settings: CompositionSettings,
    calendarInterface: CalendarInterface,
    bankingInterface: BankingInterface,
    daySummaryInterface: DaySummaryInterface,
    stepInterface: StepInterface,
    extensionInterface: ExtensionInterface,
    peopleInterface: PeopleInterface,
    locationInterface: LocationInterface,
    alarmAggregator: AlarmAggregator,
    commitsInterface: CommitsInterface,
    todoInterface: TodoInterface,
    lastAPIResponse: StateFlow<API.SyncingResponse?>,
    instantEventOpener: InstantEventOpener,
    val api: API
) : CalendarFeedApplicationState(
    store,
    screenTimeCollector,
    instantEventOpener,
    settings,
    calendarInterface,
    bankingInterface,
    daySummaryInterface,
    stepInterface,
    extensionInterface,
    peopleInterface,
    locationInterface,
    alarmAggregator,
    commitsInterface,
    todoInterface,
    lastAPIResponse,
) {
    override fun getBase64Public(): String = api.getBase64Public()
}