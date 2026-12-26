package com.myxoz.life.transactions.feed

import androidx.compose.foundation.lazy.LazyListState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.lifecore.flows.StateFlowCache
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.time.updatingTodayFlow
import com.myxoz.life.storage.api.helper.MixedBankingEntity
import com.myxoz.life.storage.interfaces.BankingInterface
import kotlinx.coroutines.launch
import java.time.LocalDate

class TransactionFeedApplicationState(
    private val bankingInterface: BankingInterface,
): ViewModel() {
    val earliestTransaction = bankingInterface.earliestTransaction
    internal val lazyListState = LazyListState()
    val transactionsOnDayCache = StateFlowCache<LocalDate, List<MixedBankingEntity>?>{
        bankingInterface.getSortedTransactionsAt(it).subscribeToColdFlow(viewModelScope, null)
    }
    fun getTransaction(date: LocalDate) = transactionsOnDayCache.get(date)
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