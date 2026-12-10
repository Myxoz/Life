package com.myxoz.life.dayoverview.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.dayoverview.DateHolder
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.time.updatingTodayFlow
import com.myxoz.life.storage.interfaces.BankingInterface
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import java.time.LocalDate

class DayOverviewTransactionModel(
    private val bankingInterface: BankingInterface,
    initialDate: LocalDate?
): ViewModel(), DateHolder {
    override val date: StateFlow<LocalDate> = when{
        initialDate != null -> MutableStateFlow(initialDate)
        else -> updatingTodayFlow().subscribeToColdFlow(viewModelScope, LocalDate.now())
    }
    @OptIn(ExperimentalCoroutinesApi::class)
    internal val transactions = date.flatMapLatest { date ->
        bankingInterface.getSortedTransactionsAt(date)
    }.subscribeToColdFlow(viewModelScope, listOf())
}