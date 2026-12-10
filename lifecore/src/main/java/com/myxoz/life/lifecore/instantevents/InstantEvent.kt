package com.myxoz.life.lifecore.instantevents

import android.app.AlarmManager
import androidx.annotation.DrawableRes
import com.myxoz.life.core.toInstant
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.navigation.LocalNavigationProvider
import com.myxoz.life.presentation.BankingFormating.formatCents
import com.myxoz.life.presentation.BankingFormating.getIcon
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.events.InstantEventFormatable.ALARMCLOCKTITLE
import com.myxoz.life.storage.api.helper.MixedBankingEntity
import com.myxoz.life.storage.api.syncables.CommitSyncable
import com.myxoz.life.storage.api.syncables.TodoSyncable
import java.time.Instant

sealed class InstantEvent(
    val timestamp: Instant,
    @DrawableRes val icon: Int,
    val subText: String,
    val openInstantEvent: InstantEventOpener.(LocalNavigationProvider) -> Unit
) {
    class AlarmClock(alarmInfo: AlarmManager.AlarmClockInfo) : InstantEvent(
        alarmInfo.triggerTime.toInstant(),
        R.drawable.alarm_clock,
        ALARMCLOCKTITLE,
        {
            openIntent(alarmInfo.showIntent)
        }
    )

    class Todo(todoSyncable: TodoSyncable) : InstantEvent(
        todoSyncable.timestamp,
        R.drawable.todos_icon,
        todoSyncable.short,
        { nav ->
            nav.navigate(NavPath.Menu.Todo.SpecificTodo(todoSyncable.id))
        }
    )

    class Transaction(transaction: MixedBankingEntity, displayTimestamp: Instant) : InstantEvent(
        displayTimestamp,
        transaction.getIcon(),
        transaction.amount.formatCents(),
        { nav ->
            nav.navigate(NavPath.Transactions.Details(transaction.key))
        }
    )

    class Commit(commitSyncable: CommitSyncable, commitTimestamp: Instant) : InstantEvent(
        commitTimestamp,
        R.drawable.commit,
        commitSyncable.repoName,
        { nav ->
            nav.navigate((NavPath.Menu.Repos.Commit(commitSyncable.commitSha)))
        }
    )
}