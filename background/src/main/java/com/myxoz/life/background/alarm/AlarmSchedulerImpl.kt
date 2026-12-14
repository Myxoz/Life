package com.myxoz.life.background.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import com.myxoz.life.lifecore.android.AlarmScheduler
import com.myxoz.life.storage.interfaces.aggregator.AlarmAggregator
import com.myxoz.life.storage.interfaces.utils.Cached
import com.myxoz.life.storage.interfaces.utils.Cached.Companion.cached
import com.myxoz.life.storage.stored.AlarmSound
import java.time.Instant

class AlarmSchedulerImpl(private val alarmAggregator: AlarmAggregator): AlarmScheduler {
    private fun alarmIntent(context: Context): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            161,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
    override fun getNextAlarm() = alarmAggregator.nextAlarmTs.value.value
    override fun resetAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(alarmIntent(context))
        alarmAggregator.nextAlarmTs.value = Cached.Null
    }
    override fun setAlarm(alarmTs: Instant, context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if(!alarmManager.canScheduleExactAlarms()){
                return
            }
        }
        alarmAggregator.nextAlarmTs.value = alarmTs.cached
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            alarmTs.toEpochMilli(),
            alarmIntent(context)
        )
    }
    override fun getSystemAlarms(context: Context): List<AlarmSound> {
        val manager = RingtoneManager(context)
        manager.setType(RingtoneManager.TYPE_ALARM)
        val cursor = manager.cursor
        val list = mutableListOf<AlarmSound>()
        while (cursor.moveToNext()) {
            val title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
            val uri = manager.getRingtoneUri(cursor.position)
            list.add(AlarmSound(title, uri))
        }
        cursor.close()
        return list
    }
}