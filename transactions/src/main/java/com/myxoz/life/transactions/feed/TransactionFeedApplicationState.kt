package com.myxoz.life.transactions.feed

import androidx.compose.foundation.lazy.LazyListState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.core.toLocalDate
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.time.updatingTodayFlow
import com.myxoz.life.storage.interfaces.BankingInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class TransactionFeedApplicationState(
    private val bankingInterface: BankingInterface,
    private val peopleInterface: PeopleInterface
): ViewModel() {
    internal val lazyListState = LazyListState()
    internal val orderedAllTransactionFlow = bankingInterface.sortedAllFlow.subscribeToColdFlow(
        viewModelScope, listOf())
    internal val lastFetchedDay = MutableStateFlow<LocalDate>(LocalDate.now().plusDays(1))

    internal fun onLastVisibleIndexChanged(lastVisibleIndex: Int) {
        val zone = ZoneId.systemDefault()
        val flat = orderedAllTransactionFlow.value.flatMap { it.second.map { it.timestamp.toLocalDate(zone) } + listOf(it.first) }
        val currentMostRecentDay = flat.firstOrNull() ?: LocalDate.now()
        var difference = flat.size - lastVisibleIndex
        viewModelScope.launch {
            while (difference < 20 || currentMostRecentDay < lastFetchedDay.value) { // At least 20 transaction
                val next = lastFetchedDay.value.minusDays(20)
                if (next < bankingInterface.earliestTransaction.value) return@launch
                val forDay = bankingInterface.prepareBeween(next, lastFetchedDay.value)
                difference += forDay
                lastFetchedDay.value = next
            }
        }
    }

    init {
        viewModelScope.launch {
            // This might be really unnecessary, but is really clean
            // This could stop an edge case if today is not yet loaded and the day flips over
            // to a new day and then the day is not added so you need to restart the app
            updatingTodayFlow.collect { date ->
                bankingInterface.prepareGetBankTransactionsAt(date)
            }
        }
    }
}