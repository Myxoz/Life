package com.myxoz.life.person.debt

import androidx.compose.foundation.lazy.LazyListState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.core.def
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.storage.interfaces.BankingInterface
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapMerge

class PersonalDebtViewModel(
    personId: Long,
    private val bankingInterface: BankingInterface,
): ViewModel() {
    private val debt = bankingInterface.getDebtFor(personId)
    @OptIn(ExperimentalCoroutinesApi::class)
    internal val debtTransactions = debt.flatMapMerge { list ->
        combine(
            list.def(emptyList()).map { syncable ->
            bankingInterface.getTransaction(syncable.key)
        }){ array ->
            array
                .filterNotNull()
                .sortedByDescending { it.timestamp }
        }
    }.subscribeToColdFlow(viewModelScope, null)
    internal var debtListState = LazyListState()
}