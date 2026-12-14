package com.myxoz.life.lifecore.android

import android.content.Context
import com.myxoz.life.storage.stored.AlarmSound
import java.time.Instant

interface AlarmScheduler {
    fun setAlarm(alarmTs: Instant, context: Context)
    fun getSystemAlarms(context: Context): List<AlarmSound>
    fun getNextAlarm(): Instant?
    fun resetAlarm(context: Context)
}