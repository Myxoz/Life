package com.myxoz.life.android

import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.myxoz.life.MainActivity
import com.myxoz.life.SyncEngine
import com.myxoz.life.activities.AlarmActivity
import com.myxoz.life.background.ContainsLifeRescheduling
import com.myxoz.life.background.PushApplicationState
import com.myxoz.life.background.alarm.AlarmReceiver
import com.myxoz.life.background.alarm.AlarmSchedulerImpl
import com.myxoz.life.background.livenotification.LiveRescheduling
import com.myxoz.life.background.notifications.createNotificationChannels
import com.myxoz.life.background.permissions.ActualPermissionChecker
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.navigation.addNavigateToRouteExtra
import com.myxoz.life.lifecore.settings.AppNavigatable
import com.myxoz.life.lifecore.settings.AppPermissionable
import com.myxoz.life.lifecore.settings.Permission
import com.myxoz.life.storage.DatabaseInterfacable
import com.myxoz.life.storage.interfaces.DatabaseInterface
import kotlinx.coroutines.flow.MutableSharedFlow

class MainApplication : Application(),
    AlarmReceiver.AlarmHandler,
    DatabaseInterfacable,
    AppPermissionable,
    AppNavigatable,
    ContainsLifeRescheduling,
    PushApplicationState
{
    // Maybe lazy
    override val dbInterface by lazy { DatabaseInterface.by(this) }
    override val channel = MutableSharedFlow<Any?>(
        replay = 0,
        extraBufferCapacity = 0
    )
    override val settingsChecker by lazy {
        Permission.SettingsChecker(
            dbInterface.keyValueStore,
            this,
            ActualPermissionChecker()
        )
    }
    val syncEngine by lazy {
        SyncEngine(dbInterface.api, settingsChecker)
    }
    override fun suggestResync() {
        syncEngine.suggestResync()
    }
    override fun stopResync() {
        syncEngine.stopResync()
    }

    override val alarmScheduler by lazy {
        AlarmSchedulerImpl(dbInterface.aggregators.alarmAggregators)
    }
    override val liveRescheduling by lazy {
        LiveRescheduling(
            this,
            dbInterface.aggregators.lifeRescheduling,
            Intent(this, MainActivity::class.java)
        )
    }
    override fun launchAlarmFullScreen(context: Context) {
        AlarmReceiver.alarmWithIntent(
            context,
            Intent(context, AlarmActivity::class.java)
        )
    }

    override fun navigateTo(route: NavPath): PendingIntent {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.addNavigateToRouteExtra(route)

        return PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels(this)
    }
}