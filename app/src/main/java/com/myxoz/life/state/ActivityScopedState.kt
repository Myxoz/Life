package com.myxoz.life.state

import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.myxoz.life.SyncEngine
import com.myxoz.life.alarm.AlarmApplicationState
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.feed.CalendarFeedApplicationState
import com.myxoz.life.feature.socialgraph.SocialGraphApplicationState
import com.myxoz.life.lifecore.android.AlarmScheduler
import com.myxoz.life.lifecore.android.ScreenTimeCollector
import com.myxoz.life.lifecore.ldc.LargeDataCache
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.map.MapApplicationState
import com.myxoz.life.quiz.BirthdayQuizApplicationState
import com.myxoz.life.state.activityscoped.AISettingsRepo
import com.myxoz.life.state.activityscoped.CalendarFeedApplicationStateImpl
import com.myxoz.life.state.activityscoped.CalendarSuperImpl
import com.myxoz.life.state.activityscoped.ContactsRepo
import com.myxoz.life.state.activityscoped.StreakRepo
import com.myxoz.life.storage.interfaces.DatabaseInterface
import com.myxoz.life.transactions.feed.TransactionFeedApplicationState
import com.myxoz.life.transactions.mycard.MyCardApplicationState
import com.myxoz.life.ui.map.MapRepo
import com.myxoz.life.ui.wrapped.WrappedActivityViewModel
import com.myxoz.life.vsc.repos.AllReposApplicationState

class ActivityScopedState(
    dbInterface: DatabaseInterface,
    val activity: ComponentActivity,
    settings: CompositionSettings,
    syncEngine: SyncEngine,
    alarmScheduler: AlarmScheduler
) {
    val screenTimeCollector = ScreenTimeCollector(activity.applicationContext)
    private val factory = viewModelFactory {
        initializer { WrappedActivityViewModel(dbInterface) }
        initializer<CalendarSuper> { CalendarSuperImpl(
            dbInterface.peopleInterface,
            activity.applicationContext,
            settings,
            dbInterface.locationInterface,
            dbInterface.calendarInterface,
            syncEngine
        ) }
        initializer<CalendarFeedApplicationState> { CalendarFeedApplicationStateImpl(
            dbInterface.keyValueStore,
            screenTimeCollector,
            settings,
            dbInterface.calendarInterface,
            dbInterface.bankingInterface,
            dbInterface.daySummaryInterface,
            dbInterface.stepInterface,
            dbInterface.extensionInterface,
            dbInterface.peopleInterface,
            dbInterface.locationInterface,
            dbInterface.commitsInterface,
            dbInterface.todoInterface,
            syncEngine.lastApiResponse,
            calendarSuper.instantEventOpener,
            dbInterface.api
        ) }
        initializer<AlarmApplicationState> { AlarmApplicationState(
            dbInterface.aggregators.alarmAggregators,
            alarmScheduler,
            dbInterface.calendarInterface,
            dbInterface.locationInterface,
        ) }
        initializer<TransactionFeedApplicationState> {
            TransactionFeedApplicationState(
                dbInterface.bankingInterface,
                dbInterface.peopleInterface
            )
        }
        initializer<MyCardApplicationState> {
            MyCardApplicationState(
                dbInterface.peopleInterface,
                dbInterface.bankingInterface,
                settings
            )
        }
        initializer<AllReposApplicationState> {
            AllReposApplicationState(dbInterface.commitsInterface)
        }
        initializer<SocialGraphApplicationState> {
            SocialGraphApplicationState(
                dbInterface.peopleInterface,
                dbInterface.calendarInterface,
                dbInterface.aggregators.socialGraphAggregator
            )
        }
        initializer<BirthdayQuizApplicationState> {
            BirthdayQuizApplicationState(dbInterface.peopleInterface, settings)
        }
        initializer<MapApplicationState> {
            MapApplicationState(
                dbInterface.locationInterface,
                settings.localSettings,
                activity.applicationContext
            )
        }
    }
    val largeDataCache = LargeDataCache()
    val wrappedActivityViewModel: WrappedActivityViewModel by activity.viewModels { factory }
    val calendarSuper: CalendarSuper by activity.viewModels { factory }
    val calendarFeedApplicationState: CalendarFeedApplicationState by activity.viewModels { factory }
    val alarmRepo: AlarmApplicationState by activity.viewModels { factory }
    val transactionFeedApplicationState: TransactionFeedApplicationState by activity.viewModels { factory }
    val myCardApplicationState: MyCardApplicationState by activity.viewModels { factory }
    val allReposApplicationState: AllReposApplicationState by activity.viewModels { factory }
    val socialGraphApplicationState: SocialGraphApplicationState by activity.viewModels { factory }
    val birthdayQuizApplicationState: BirthdayQuizApplicationState by activity.viewModels { factory }
    val mapApplicationState: MapApplicationState by activity.viewModels { factory }
    val contactsRepo = ContactsRepo(dbInterface)
    val aiSettingsRepo = AISettingsRepo(dbInterface)
    val streakRepo = StreakRepo(dbInterface)
}