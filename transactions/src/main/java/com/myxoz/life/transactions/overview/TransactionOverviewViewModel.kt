package com.myxoz.life.transactions.overview

import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.ldc.LargeDataCache
import com.myxoz.life.storage.api.syncables.TransactionSplitSyncable
import com.myxoz.life.storage.api.syncables.additionals.TransactionSplitPart
import com.myxoz.life.storage.dbwrapper.state.KeyValueStore
import com.myxoz.life.storage.interfaces.BankingDisplayEntityKey
import com.myxoz.life.storage.interfaces.BankingInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.stored.TransactionStored
import com.myxoz.life.transactions.feed.TransactionFeedApplicationState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class TransactionOverviewViewModel(
    key: BankingDisplayEntityKey,
    internal val bankingInterface: BankingInterface,
    internal val transactionFeedApplicationState: TransactionFeedApplicationState,
    internal val largeDataCache: LargeDataCache,
    keyValueStore: KeyValueStore,
    internal val peopleInterface: PeopleInterface
): ViewModel() {
    internal val showBalance = keyValueStore.getAsWritableMutableState(TransactionStored.ShowBalance.key, false)
    internal val transaction = bankingInterface.getTransaction(key).filterNotNull().subscribeToColdFlow(viewModelScope, null)
    private val allPeople = peopleInterface.getAllPeople()
    @OptIn(ExperimentalCoroutinesApi::class)
    internal val personWithIban = transaction.flatMapLatest { entity ->
        allPeople.map { it.find { person -> person.iban == entity?.iban } }
            .subscribeToColdFlow(viewModelScope, null)
    }
    internal val split = bankingInterface.getSplitFlow(key).map { it?.value }.subscribeToColdFlow(viewModelScope, null)
    internal val editingSplit = MutableStateFlow<SplitEditable?>(null)
    internal suspend fun deleteSplit(split: TransactionSplitSyncable) = bankingInterface.deleteSplit(split)
    internal suspend fun saveAndSyncSplit() {
        val editSplit = editingSplit.value ?: return // Not editing
        if(editSplit.splits.isEmpty()) { // Empty splits should be deleted
            when(editSplit) { // I fking love kotlins when's
                is SplitEditable.NewSplit -> { /* Just discard */ }
                is SplitEditable.ExistingSplit -> {
                    bankingInterface.deleteSplit(editSplit.backingSplit)
                }
            }
        } else {
            when(editSplit) {
                is SplitEditable.ExistingSplit -> {
                    bankingInterface.updateSplit(editSplit.splits, editSplit.backingSplit, null)
                }
                is SplitEditable.NewSplit -> {
                    val trans = transaction.value ?: return
                    // If we have no transaction, wait for it to load

                    bankingInterface.updateSplit(editSplit.splits, null, trans)
                }
            }
        }
        // Reset
        editingSplit.value = null
    }

    internal fun discard() {
        editingSplit.value = null
    }

    internal fun startEditing() {
        val backingSplit = split.value
        editingSplit.value = if(backingSplit == null) SplitEditable.NewSplit() else SplitEditable.ExistingSplit(backingSplit)
    }
    internal sealed class SplitEditable(initialSplits: List<TransactionSplitPart>) {
        internal val splits = initialSplits.toMutableStateList()
        internal class NewSplit: SplitEditable(listOf())
        internal class ExistingSplit(val backingSplit: TransactionSplitSyncable): SplitEditable(listOf())
    }
}