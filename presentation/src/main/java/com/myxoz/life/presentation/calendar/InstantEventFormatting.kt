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

class InstantEventFormatting(@DrawableRes val icon: Int, val subText: String) {
    companion object {
        fun InstantEvent.formattable() =
            when(this) {
                is SystemAlarm -> InstantEventFormatting(
                    R.drawable.alarm_clock,
                    SYSTEMALARMTITLE,
                )
                is Todo -> InstantEventFormatting(
                    R.drawable.todos_icon,
                    todoSyncable.short,
                )
                is Transaction -> InstantEventFormatting(
                    transaction.getIcon(),
                    transaction.amount.formatCents(),
                )
                is Commit -> InstantEventFormatting(
                    R.drawable.commit,
                    commitSyncable.repoName,
                )
                is LifeAlarmClock -> InstantEventFormatting(
                    R.drawable.alarm_clock,
                    ALARMCLOCKTITLE
                )
            }
    }
}