package com.myxoz.life.dayoverview.overview

import android.annotation.SuppressLint
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.core.atEndAsInstant
import com.myxoz.life.core.atStartAsInstant
import com.myxoz.life.core.minus
import com.myxoz.life.dayoverview.DateHolder
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.android.ScreenTimeCollector
import com.myxoz.life.lifecore.flows.StateFlowCache
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.time.updatingTodayFlow
import com.myxoz.life.lifeui.diagrams.PieChart
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.api.syncables.PersonSyncable
import com.myxoz.life.storage.api.syncables.ProfilePictureSyncable
import com.myxoz.life.storage.interfaces.BankingInterface
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.DaySummaryInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.interfaces.StepInterface
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class DayOverviewViewModel(
    private val daySummaryInterface: DaySummaryInterface,
    private val peopleInterface: PeopleInterface,
    private val bankingInterface: BankingInterface,
    private val stepInterface: StepInterface,
    private val calendarInterface: CalendarInterface,
    private val screenTimeCollector: ScreenTimeCollector,
    private val settings: CompositionSettings,
    initialDate: LocalDate?
): ViewModel(), DateHolder {
    internal val screenTimeDetailsPath = NavPath.FullDay.ScreenTime(initialDate?.toEpochDay())
    internal val transactionDetailsPath = NavPath.FullDay.Transactions(initialDate?.toEpochDay())
    override val date = when{
        initialDate != null -> MutableStateFlow(initialDate)
        else -> updatingTodayFlow.subscribeToColdFlow(viewModelScope, LocalDate.now())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    internal val birthdays = date.flatMapLatest { date ->
        peopleInterface.getPeopleWithBirthdayAt(date)
    }.subscribeToColdFlow(viewModelScope, listOf())

    @OptIn(ExperimentalCoroutinesApi::class)
    internal val daySummary = date.flatMapLatest { date ->
        daySummaryInterface.getDaySummary(date).map { it?.value }
    }.subscribeToColdFlow(viewModelScope, null)

    @OptIn(ExperimentalCoroutinesApi::class)
    internal val steps = combine(date, updatingTodayFlow) { date, today ->
        date to today
    }.flatMapLatest { (date, today) ->
        when {
            date == today && settings.hasAssured(Feature.StepCounting) -> stepInterface.steps
            date < today -> daySummary.map { it?.steps?.toLong() }
            else -> flowOf(null)
        }
    }.subscribeToColdFlow(viewModelScope, null)

    @OptIn(ExperimentalCoroutinesApi::class)
    internal val transactions = date.flatMapLatest { date ->
        bankingInterface.getSortedTransactionsAt(date)
    }.subscribeToColdFlow(viewModelScope, listOf())

    internal val zone = ZoneId.systemDefault()

    @SuppressLint("MissingPermission")
    @OptIn(ExperimentalCoroutinesApi::class)
    internal val screenTime = combine(date, updatingTodayFlow) { date, today ->
        date to today
    }.flatMapLatest { (date, today) ->
        when {
            date == today && settings.hasAssured(Feature.ScreenTime) -> screenTimeCollector.getTotalScreenTimeOnAsFlow(date, zone, 1.minutes)
            date < today -> daySummary.map { it?.screenTime }
            else -> flowOf(null)
        }
    }.subscribeToColdFlow(viewModelScope, null)

    private val birthdayPictureFlowCache = StateFlowCache<Long, Bitmap?> { personId ->
        peopleInterface.getProfilePicture(personId).map { ppSyncable ->
            ProfilePictureSyncable.base64ToBitmap(ppSyncable?.bitmapBase64 ?: return@map null)
        }.subscribeToColdFlow(viewModelScope, null)
    }
    internal fun getProfilePicture(person: PersonSyncable) = birthdayPictureFlowCache.get(person.id)

    @OptIn(ExperimentalCoroutinesApi::class)
    internal val chart = date.flatMapLatest { date ->
        calendarInterface.eventsForDay(date).map { events ->
            if(events.isNullOrEmpty()) return@map emptyMap()
            val startOfDay = date.atStartAsInstant(zone)
            val endOfDay = date.atEndAsInstant(zone)
            events
                .groupingBy { it.raw.formattable() }
                .fold(Duration.ZERO) { acc, event ->
                    val startOfEvent = event.raw.eventTime.start.coerceAtLeast(startOfDay)
                    val endOfEvent = event.raw.eventTime.end.coerceAtMost(endOfDay)
                    acc + (endOfEvent - startOfEvent)
                }
                .entries
                .associate { (display, totalDuration) ->
                    display.displayName to PieChart.Companion.PieChartPart(display.bg, totalDuration/1.hours)
                }
        }
    }.subscribeToColdFlow(viewModelScope, emptyMap())
}