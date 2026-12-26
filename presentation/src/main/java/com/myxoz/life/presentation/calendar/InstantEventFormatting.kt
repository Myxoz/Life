package com.myxoz.life.presentation.calendar

import androidx.annotation.DrawableRes
import com.myxoz.life.lifecore.instantevents.InstantEvent
import com.myxoz.life.lifecore.instantevents.InstantEvent.Commit
import com.myxoz.life.lifecore.instantevents.InstantEvent.LifeAlarmClock
import com.myxoz.life.lifecore.instantevents.InstantEvent.SystemAlarm
import com.myxoz.life.lifecore.instantevents.InstantEvent.Todo
import com.myxoz.life.lifecore.instantevents.InstantEvent.Transaction
import com.myxoz.life.presentation.BankingFormating.formatCents
import com.myxoz.life.presentation.BankingFormating.getIcon
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.events.InstantEventFormatable.ALARMCLOCKTITLE
import com.myxoz.life.presentation.events.InstantEventFormatable.SYSTEMALARMTITLE
import java.time.Instant

class InstantEventFormatting(@DrawableRes val icon: Int, val subText: String, val timestamp: Instant) {
    companion object {
        fun InstantEvent.formattable() =
            when(this) {
                is SystemAlarm -> InstantEventFormatting(
                    R.drawable.alarm_clock,
                    SYSTEMALARMTITLE,
                    timestamp
                )
                is Todo -> InstantEventFormatting(
                    R.drawable.todos_icon,
                    todoSyncable.short,
                    timestamp
                )
                is Transaction -> InstantEventFormatting(
                    transaction.getIcon(),
                    transaction.amount.formatCents(),
                    timestamp
                )
                is Commit -> InstantEventFormatting(
                    R.drawable.commit,
                    commitSyncable.repoName,
                    timestamp
                )
                is LifeAlarmClock -> InstantEventFormatting(
                    R.drawable.alarm_clock,
                    ALARMCLOCKTITLE,
                    timestamp
                )
            }
    }
}