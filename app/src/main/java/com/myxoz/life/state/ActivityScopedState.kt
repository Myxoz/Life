package com.myxoz.life.state

import android.content.ComponentName
import android.content.Intent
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
import com.myxoz.life.lifecore.android.openLink
import com.myxoz.life.lifecore.ldc.BankParser
import com.myxoz.life.lifecore.ldc.LargeDataCache
import com.myxoz.life.lifecore.ldc.PhoneNumberParser
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.lifeui.navresultregistry.NavResultRegistry
import com.myxoz.life.map.MapApplicationState
import com.myxoz.life.person.DeviceContactRepo
import com.myxoz.life.person.contactslist.ContactsApplicationState
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting
import com.myxoz.life.quiz.BirthdayQuizApplicationState
import com.myxoz.life.state.activityscoped.CalendarFeedApplicationStateImpl
import com.myxoz.life.state.activityscoped.CalendarSuperImpl
import com.myxoz.life.storage.interfaces.DatabaseInterface
import com.myxoz.life.transactions.feed.TransactionFeedApplicationState
import com.myxoz.life.transactions.mycard.MyCardApplicationState
import com.myxoz.life.vsc.repos.AllReposApplicationState

class ActivityScopedState(
    dbInterface: DatabaseInterface,
    val activity: ComponentActivity,
    settings: CompositionSettings,
    syncEngine: SyncEngine,
    alarmScheduler: AlarmScheduler,
    navResultRegistry: NavResultRegistry
) {
    val screenTimeCollector = ScreenTimeCollector(activity.applicationContext)
    private val factory = viewModelFactory {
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
            dbInterface.aggregators.alarmAggregators,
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
        initializer<ContactsApplicationState> {
            ContactsApplicationState(
                navResultRegistry,
                platformOpener,
                dbInterface.peopleInterface,
                dbInterface.extensionInterface,
                activity.applicationContext
            )
        }
    }
    val largeDataCache = LargeDataCache()
    val bankParser = BankParser(largeDataCache.bankMap)
    val phoneNumberParser = PhoneNumberParser(largeDataCache.mobileCountryCodes, largeDataCache.carrierMap, largeDataCache.vorwahlMap, activity.applicationContext)
    val platformOpener = object: SocialEventPlatformFormatting.PlatformOpener {
        override fun web(url: String) = openLink(activity.applicationContext, url)
        override fun intent(componentName: ComponentName, extras: List<Pair<String, String>>) {
            val intent = Intent(Intent.ACTION_MAIN)
            intent.component = componentName
            extras.forEach { intent.putExtra(it.first, it.second) }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activity.applicationContext.startActivity(intent)
        }
    }
    val deviceContactRepo = DeviceContactRepo(activity.applicationContext, dbInterface.appScope)
    // val wrappedActivityViewModel: WrappedActivityViewModel by activity.viewModels { factory }
    val calendarSuper: CalendarSuper by activity.viewModels { factory }
    val calendarFeedApplicationState: CalendarFeedApplicationState by activity.viewModels { factory }
    val alarmRepo: AlarmApplicationState by activity.viewModels { factory }
    val transactionFeedApplicationState: TransactionFeedApplicationState by activity.viewModels { factory }
    val myCardApplicationState: MyCardApplicationState by activity.viewModels { factory }
    val allReposApplicationState: AllReposApplicationState by activity.viewModels { factory }
    val socialGraphApplicationState: SocialGraphApplicationState by activity.viewModels { factory }
    val birthdayQuizApplicationState: BirthdayQuizApplicationState by activity.viewModels { factory }
    val mapApplicationState: MapApplicationState by activity.viewModels { factory }
    val contactsApplicationState: ContactsApplicationState by activity.viewModels { factory }
}