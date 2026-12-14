package com.myxoz.life.background.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager

object AlarmChannel {
    fun ensureExists(nm: NotificationManager) {
        val channel = NotificationChannel(
            "alarm_channel",
            "Alarm",
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.setSound(null, null) // we control sound manually
        channel.enableVibration(true)

        channel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        nm.createNotificationChannel(channel)
    }
}
