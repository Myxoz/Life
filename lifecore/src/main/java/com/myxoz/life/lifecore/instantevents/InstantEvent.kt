package com.myxoz.life.lifecore.instantevents

import android.app.AlarmManager
import com.myxoz.life.core.toInstant
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.navigation.LocalNavigationProvider
import com.myxoz.life.storage.api.helper.MixedBankingEntity
import com.myxoz.life.storage.api.syncables.CommitSyncable
import com.myxoz.life.storage.api.syncables.TodoSyncable
import java.time.Instant

sealed class InstantEvent(
    val timestamp: Instant,
    val openInstantEvent: InstantEventOpener.(LocalNavigationProvider) -> Unit
) {
    class SystemAlarm(val alarmInfo: AlarmManager.AlarmClockInfo) : InstantEvent(
        alarmInfo.triggerTime.toInstant(),
        {
            openIntent(alarmInfo.showIntent)
        }
    )

    class LifeAlarmClock(val nextAlarmTs: Instant) : InstantEvent(
        nextAlarmTs,
        { nav ->
            nav.navigate(NavPath.Menu.Alarm.AlarmClock)
        }
    )

    class Todo(val todoSyncable: TodoSyncable) : InstantEvent(
        todoSyncable.timestamp,
        { nav ->
            nav.navigate(NavPath.Menu.Todo.SpecificTodo(todoSyncable.id))
        }
    )

    class Transaction(val transaction: MixedBankingEntity, displayTimestamp: Instant) : InstantEvent(
        displayTimestamp,
        { nav ->
            nav.navigate(NavPath.Transactions.Details(transaction.key.first, transaction.key.second))
        }
    )

    class Commit(val commitSyncable: CommitSyncable, commitTimestamp: Instant) : InstantEvent(
        commitTimestamp,
        { nav ->
            nav.navigate((NavPath.Menu.Repos.Commit(commitSyncable.commitSha)))
        }
    )
}