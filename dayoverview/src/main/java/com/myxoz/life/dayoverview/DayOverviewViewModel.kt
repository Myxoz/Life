package com.myxoz.life.dayoverview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.time.updatingTodayFlow
import com.myxoz.life.storage.api.syncables.FullDaySyncable
import com.myxoz.life.storage.interfaces.DaySummaryInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.interfaces.StepInterface
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import java.time.LocalDate
import kotlin.collections.listOf

class DayOverviewViewModel(
    private val daySummaryInterface: DaySummaryInterface,
    private val peopleInterface: PeopleInterface,
    private val stepInterface: StepInterface,
    initialDate: LocalDate?
): ViewModel() {
    // Semantic value: 0 == today, due to pending intent targetRoute, which isn't computable
    // And jep the resulting bug is that 1.1.1970 always displays the current day in the dayoverview, congrats for finding out
    val date: StateFlow<LocalDate> =
        if(initialDate != null)
            MutableStateFlow(initialDate)
        else
            updatingTodayFlow().subscribeToColdFlow(viewModelScope, LocalDate.now())

    @OptIn(ExperimentalCoroutinesApi::class)
    val birthdays = date.flatMapLatest { date ->
        peopleInterface.getPeopleWithBirthdayAt(date)
    }.subscribeToColdFlow(viewModelScope, listOf())

    val daySummary = dbInterface.daySummaryInterface
        .getDaySummary(initialDate)
        .subscribeToColdFlow(viewModelScope, null)

    val transactions = dbInterface.bankingInterface
        .getSortedTransactionsAt(initialDate)
        .subscribeToColdFlow(viewModelScope, listOf())

    val pieChart = dbInterface.aggregators.daySummaryAggregator
        .getDayPieChart(initialDate)
        .subscribeToColdFlow(viewModelScope, mapOf())

    val getAllSteps = dbInterface.stepInterface.steps
    fun getStepsFor(it: LocalDate) = dbInterface.stepInterface.getStepsCached(it)

    val liveScreenTime = dbInterface.aggregators.daySummaryAggregator.getScreenTimeOnDayLive(initialDate)
    val screentimeFlow = dbInterface.aggregators.daySummaryAggregator.getScreenTimeForDay(initialDate)
    // Used for Liffy TODO Consider wether needed
    fun getLastNDaysAsNonFlow(days: Int) = dbInterface.daySummaryInterface.getLastNDaysAsNonFlow(days)

    suspend fun setAndStageDaySummary(fullDayEvent: FullDaySyncable) = dbInterface.daySummaryInterface.setAndStageDaySummary(fullDayEvent)
    val birthdayProfilePics = birthdays.map { it.map { person ->
        person to dbInterface.aggregators.peopleAggregator.getProfilePicture(person.id)
    } }.subscribeToColdFlow(viewModelScope, listOf())
}