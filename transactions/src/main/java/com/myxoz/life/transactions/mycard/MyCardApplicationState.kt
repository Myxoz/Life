package com.myxoz.life.transactions.mycard

import androidx.lifecycle.ViewModel
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.storage.interfaces.BankingInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.stored.TransactionStored

class MyCardApplicationState(
    peopleInterface: PeopleInterface,
    bankingInterface: BankingInterface,
    settings: CompositionSettings,
): ViewModel() {
    internal val self = peopleInterface.meFlow
    internal val showBalance = settings.localSettings.getAsWritableMutableState(TransactionStored.ShowBalance.key, false)
    internal val balance = bankingInterface.balance
    internal fun toggleBalance() {
        showBalance.value = !showBalance.value
    }
}