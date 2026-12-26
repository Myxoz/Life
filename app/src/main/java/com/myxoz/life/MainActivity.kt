package com.myxoz.life

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.myxoz.life.alarm.screens.AlarmScreen
import com.myxoz.life.alarm.screens.AlarmSoundSettings
import com.myxoz.life.android.MainApplication
import com.myxoz.life.background.permissions.ActualServiceController
import com.myxoz.life.calendar.feed.HomeComposable
import com.myxoz.life.calendar.fullscreenevent.FullScreenEvent
import com.myxoz.life.calendar.fullscreenevent.InspectedEventViewModel
import com.myxoz.life.calendar.search.AdvancedSearch
import com.myxoz.life.dayoverview.overview.DayOverviewComposable
import com.myxoz.life.dayoverview.overview.DayOverviewViewModel
import com.myxoz.life.dayoverview.screentime.ScreenTimeOverview
import com.myxoz.life.dayoverview.screentime.ScreenTimeOverviewModel
import com.myxoz.life.dayoverview.transactions.DayOverviewTransactionModel
import com.myxoz.life.dayoverview.transactions.TransactionList
import com.myxoz.life.feature.socialgraph.SocialGraph
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.android.image.ImagePicker
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifecore.fullscreenevent.FullScreenableNavType
import com.myxoz.life.lifecore.navigation.NavigationIntentProvider
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.settings.LocalSettings
import com.myxoz.life.lifeui.navresultregistry.NavResultRegistry
import com.myxoz.life.lifeui.providers.LocalColors
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberTextSelectionColors
import com.myxoz.life.lifeui.reusedcompose.systemColorScheme
import com.myxoz.life.map.MapBoxMap
import com.myxoz.life.map.MapViewModel
import com.myxoz.life.menu.DebugScreen
import com.myxoz.life.menu.InformationComposable
import com.myxoz.life.menu.MoreMenuComposable
import com.myxoz.life.menu.menulist.MenuListComposable
import com.myxoz.life.menu.settings.PreferenceComposable
import com.myxoz.life.menu.settings.SettingsPermissionComposable
import com.myxoz.life.person.contactslist.ContactsFeed
import com.myxoz.life.person.debt.FullScreenDebt
import com.myxoz.life.person.debt.PersonalDebtViewModel
import com.myxoz.life.person.displayperson.ProfileFullScreen
import com.myxoz.life.person.displayperson.ProfileInfoModel
import com.myxoz.life.quiz.BirthdayGuesser
import com.myxoz.life.state.ActivityScopedState
import com.myxoz.life.todos.FullScreenTodo
import com.myxoz.life.todos.TodoViewModel
import com.myxoz.life.transactions.feed.TransactionFeed
import com.myxoz.life.transactions.mycard.MyCard
import com.myxoz.life.transactions.overview.TransactionOverview
import com.myxoz.life.transactions.overview.TransactionOverviewViewModel
import com.myxoz.life.vsc.commits.CommitViewModel
import com.myxoz.life.vsc.commits.FullScreenCommit
import com.myxoz.life.vsc.repos.FullScreenRepos
import com.myxoz.life.vsc.singlerepo.FullScreenRepo
import com.myxoz.life.vsc.singlerepo.RepoViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.time.LocalDate
import kotlin.reflect.typeOf
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    private val lifeApplication by lazy { application as MainApplication }
    private val dbInterface by lazy { lifeApplication.dbInterface }
    private val permissionChecker by lazy { lifeApplication.settingsChecker }
    private val settings by lazy { CompositionSettings(
        permissionChecker,
        this,
        ActualServiceController()
    ) }
    private val navResultRegistry = NavResultRegistry()

    private val activityScopedState by lazy {
        ActivityScopedState(
            dbInterface,
            this,
            settings,
            lifeApplication.syncEngine,
            lifeApplication.alarmScheduler,
            navResultRegistry
        )
    }
    private lateinit var imagePicker: ImagePicker
    private val navigationIntentProvider by lazy {
        NavigationIntentProvider(Intent(applicationContext, MainActivity::class.java).apply { action = Intent.ACTION_VIEW })

    }
    private var stashedRoute: NavPath? = null
    private var controller: NavController? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePicker = ImagePicker(this)
        CoroutineScope(Dispatchers.IO).launch {
            if(settings.hasAssured(Feature.AddNewPerson))
                activityScopedState.contactsApplicationState.requestRefetchDeviceContacts()
            // activityScopedState.largeDataCache.preloadAll(applicationContext) THIS HAS BEEN HERE FOR TOO LONG
        }
        handleIntent(intent)
        enableEdgeToEdge(SystemBarStyle.dark(0), SystemBarStyle.dark(0))
        val navigationTransitionSpec: FiniteAnimationSpec<Float> = tween(250)
        val enterRightTransition: EnterTransition = slideInHorizontally { -it / 2 } + fadeIn(navigationTransitionSpec)
        val enterLeftTransition: EnterTransition = slideInHorizontally { it / 2 } + fadeIn(navigationTransitionSpec)
        val exitRightTransition: ExitTransition = slideOutHorizontally { it/2 } + fadeOut(navigationTransitionSpec)
        val exitLeftTransition: ExitTransition = slideOutHorizontally { -it/2 } + fadeOut(navigationTransitionSpec)
        setContent {
            val navController = rememberNavController()
            controller = navController
            val localNavImpl = remember {
                LocalNavigationProviderImpl(
                    navController,
                    activityScopedState.calendarFeedApplicationState,
                    navResultRegistry
                )
            }
            val colorScheme = systemColorScheme()
            val selectionColors = rememberTextSelectionColors(colorScheme)
            CompositionLocalProvider(
                LocalSettings provides settings,
                LocalNavigation provides localNavImpl,
                LocalColors provides colorScheme,
                LocalTextSelectionColors provides selectionColors
            ) {
                LaunchedEffect(Unit) {
                    intent?.let {
                        val bundle = intent.extras
                        if (bundle != null) {
                            val keys = bundle.keySet()
                            val it = keys.iterator()
                            while (it.hasNext()) {
                                val key = it.next()
                                Log.d("Activity","[" + key + " = " + bundle.get(key) + "]")
                            }
                        }
                    }
                    // Routine checks
                    // if(!settings.features.stepCounting.has.value){
                    //  db.proposedSteps.clearAll() // Not recording is expensive, we just discard all proposedSteps each time
                    // 26.1.2026 There must be a better solution for this
                    // No way! We actually did it 25.03.2026. Reach for the stars, everything will fix itself eventually.
                }
                var showHome by remember { mutableStateOf(stashedRoute==null) }
                NavHost(
                    navController = navController,
                    startDestination = NavPath.Home,
                    modifier = Modifier.fillMaxSize().background(Theme.background),
                    enterTransition = {enterLeftTransition},
                    exitTransition = {exitLeftTransition},
                    popEnterTransition = {enterRightTransition},
                    popExitTransition = {exitRightTransition},
                    predictivePopEnterTransition = {enterRightTransition},
                    predictivePopExitTransition = {exitRightTransition},
                ) {
                    //  Calendar Feature
                    composable<NavPath.Home> {
                        if(!showHome) return@composable
                        HomeComposable(activityScopedState.calendarFeedApplicationState, activityScopedState.calendarSuper)
                    }
                    composable<NavPath.FullScreenSyncable>(
                        typeMap = mapOf(
                            typeOf<FullScreenable>() to FullScreenableNavType
                        )
                    ) {
                        val route = it.toRoute<NavPath.FullScreenSyncable>()
                        val inspectedEventViewModel = viewModel {
                            InspectedEventViewModel(
                                route,
                                dbInterface.extensionInterface,
                                activityScopedState.calendarSuper,
                                dbInterface.locationInterface,
                                dbInterface.peopleInterface,
                                dbInterface.todoInterface,
                                dbInterface.calendarInterface,
                                dbInterface.bankingInterface
                            )
                        }
                        FullScreenEvent(inspectedEventViewModel)
                    }
                    composable<NavPath.AdvancedSearch> {
                        AdvancedSearch(activityScopedState.calendarSuper)
                    }

                    // DayOverview-Feature
                    composable<NavPath.FullDay.Overview> {
                        val route = it.toRoute<NavPath.FullDay.Overview>()
                        val dayOverviewModel = viewModel {
                            DayOverviewViewModel(
                                dbInterface.daySummaryInterface,
                                dbInterface.peopleInterface,
                                dbInterface.bankingInterface,
                                dbInterface.stepInterface,
                                dbInterface.calendarInterface,
                                activityScopedState.screenTimeCollector,
                                settings,
                                route.dateElseToday?.let { LocalDate.ofEpochDay(it) }
                            )
                        }
                        DayOverviewComposable(dayOverviewModel)
                    }
                    composable<NavPath.FullDay.ScreenTime> {
                        val route = it.toRoute<NavPath.FullDay.ScreenTime>()
                        val screenTimeOverviewModel = viewModel {
                            ScreenTimeOverviewModel(
                                dbInterface.daySummaryInterface,
                                activityScopedState.screenTimeCollector,
                                settings,
                                route.dateElseToday?.let { LocalDate.ofEpochDay(it) }
                            )
                        }
                        ScreenTimeOverview(screenTimeOverviewModel)
                    }
                    composable<NavPath.FullDay.Transactions> {
                        val route = it.toRoute<NavPath.FullDay.Transactions>()
                        val dayOverviewTransactionModel = viewModel {
                            DayOverviewTransactionModel(
                                dbInterface.bankingInterface,
                                route.dateElseToday?.let { LocalDate.ofEpochDay(it) }
                            )
                        }
                        TransactionList(dayOverviewTransactionModel)
                    }

                    // Alarm-Feature
                    composable<NavPath.Menu.Alarm.AlarmClock> {
                        AlarmScreen(activityScopedState.alarmRepo)
                    }
                    composable<NavPath.Menu.Alarm.SoundSettings> {
                        AlarmSoundSettings(activityScopedState.alarmRepo)
                    }

                    // Transaction-Feature
                    composable<NavPath.Transactions.Feed> {
                        TransactionFeed(activityScopedState.transactionFeedApplicationState)
                    }
                    composable<NavPath.Transactions.Details> {
                        val route = it.toRoute<NavPath.Transactions.Details>()
                        val transactionOverviewViewModel = viewModel {
                            TransactionOverviewViewModel(
                                route.first to route.second,
                                dbInterface.bankingInterface,
                                activityScopedState.transactionFeedApplicationState,
                                activityScopedState.bankParser,
                                dbInterface.keyValueStore,
                                dbInterface.peopleInterface
                            )
                        }
                        TransactionOverview(transactionOverviewViewModel)
                    }
                    composable<NavPath.Transactions.Me> {
                        MyCard(activityScopedState.bankParser, activityScopedState.myCardApplicationState)
                    }

                    // VSC-Feature (Version Control, Git, GitHub)
                    composable<NavPath.Menu.Repos.AllRepos> {
                        FullScreenRepos(activityScopedState.allReposApplicationState)
                    }
                    composable<NavPath.Menu.Repos.Repo> {
                        val route = it.toRoute<NavPath.Menu.Repos.Repo>()
                        val repoViewModel = viewModel {
                            RepoViewModel(dbInterface.commitsInterface, route.name)
                        }
                        FullScreenRepo(repoViewModel)
                    }
                    composable<NavPath.Menu.Repos.Commit> {
                        val route = it.toRoute<NavPath.Menu.Repos.Commit>()
                        val commitViewModel = viewModel {
                            CommitViewModel(dbInterface.commitsInterface, route.sha)
                        }
                        FullScreenCommit(commitViewModel)
                    }

                    // SocialGraph-Feature
                    composable<NavPath.Menu.SocialGraph> {
                        SocialGraph(activityScopedState.socialGraphApplicationState)
                    }

                    composable<NavPath.Menu.BirthdayQuiz>{
                        BirthdayGuesser(activityScopedState.birthdayQuizApplicationState)
                    }

                    // T0DO Feature
                    composable<NavPath.Menu.Todo.SpecificTodo> {
                        val route = it.toRoute<NavPath.Menu.Todo.SpecificTodo>()
                        val todoViewModel = viewModel {
                            TodoViewModel(dbInterface.todoInterface, route.id)
                        }
                        FullScreenTodo(todoViewModel)
                    }

                    // More-Menu
                    composable<NavPath.Menu.MenuItems>{
                        MenuListComposable(navigationIntentProvider)
                    }
                    composable<NavPath.Menu.More.MoreList> {
                        MoreMenuComposable(navigationIntentProvider)
                    }
                        composable<NavPath.Menu.More.Settings.Preferences> {
                            PreferenceComposable()
                        }
                        composable<NavPath.Menu.More.Settings.Permissions> {
                            SettingsPermissionComposable(
                                dbInterface.api::testSign,
                                activityScopedState.calendarFeedApplicationState::getBase64Public,
                            )
                        }
                    composable<NavPath.Menu.More.Debug> {
                        DebugScreen(
                            dbInterface.debugInterface,
                            dbInterface.stepInterface,
                            lifeApplication.alarmScheduler,
                        )
                    }
                    composable<NavPath.Menu.More.Information> {
                        InformationComposable()
                    }

                    // Streak
                    composable<NavPath.Menu.Streak.AllStreaks> {
                        Text("All Streaks TODO")
                    }
                    composable<NavPath.Menu.Streak.SpecificStreak.FullScreen> {
                        Text("Specific Streak TODO")
                    }
                    composable<NavPath.Menu.Streak.SpecificStreak.EditStreak> {
                        Text("Edit Streak TODO")
                    }

                    // Map
                    composable<NavPath.Menu.Map>(
                        exitTransition = { slideOutHorizontally { it } },
                        enterTransition = { slideInHorizontally { it } },
                        popExitTransition = { slideOutHorizontally { it } },
                        popEnterTransition = { slideInHorizontally { it } },
                    ){
                        val initialId = it.toRoute<NavPath.Menu.Map>()
                        val viewModel = viewModel {
                            MapViewModel(
                                activityScopedState.mapApplicationState,
                                dbInterface.locationInterface,
                                initialId.focusedLocation
                            )
                        }
                        MapBoxMap(activityScopedState.mapApplicationState)
                    }

                    composable<NavPath.Menu.Wrapped> {
                        // To come LifeWrappedScreen(activityScopedState.wrappedActivityViewModel)
                    }

                    // Contacts
                    composable<NavPath.Menu.Contacts.List> {
                        ContactsFeed(activityScopedState.contactsApplicationState)
                    }
                    composable<NavPath.Menu.Contacts.SpecificPerson.FullScreen> {
                        val route = it.toRoute<NavPath.Menu.Contacts.SpecificPerson.FullScreen>()
                        val profileInfoModel = viewModel {
                            ProfileInfoModel(
                                route.personId,
                                activityScopedState.bankParser,
                                activityScopedState.platformOpener,
                                activityScopedState.phoneNumberParser,
                                dbInterface.aggregators.peopleEventAggregator,
                                activityScopedState.deviceContactRepo,
                                dbInterface.peopleInterface,
                                dbInterface.locationInterface,
                                dbInterface.bankingInterface

                            )
                        }
                        ProfileFullScreen(imagePicker, profileInfoModel)
                    }
                    composable<NavPath.Menu.Contacts.SpecificPerson.DebtFeed>{
                        val route = it.toRoute<NavPath.Menu.Contacts.SpecificPerson.DebtFeed>()
                        val personalDebtViewModel = viewModel {
                            PersonalDebtViewModel(
                                route.personId,
                                dbInterface.bankingInterface
                            )
                        }
                        FullScreenDebt(personalDebtViewModel)
                    }
                }
                LaunchedEffect(Unit) {
                    if(stashedRoute!=null) {
                        stashedRoute?.let {
                            navController.navigate(it)
                            stashedRoute = null
                            delay(250.milliseconds)
                            showHome = true
                        }
                    }
                }
            }
        }
    }
    private fun handleIntent(intent: Intent){
        Log.w("Activity", "Might be an old intent")
        // TODO Handled via channel
        val route = Json.decodeFromString<NavPath>(intent.getStringExtra("targetRoute") ?: return)
        val navController = controller
        if(navController!=null) {
            navController.navigate(route)
        } else {
            stashedRoute = route
        }
    }
    override fun onNewIntent(intent: Intent) {
        Log.w("Activity","New Intent")
        super.onNewIntent(intent)
        handleIntent(intent)
    }
    override fun onResume() {
        super.onResume()
        lifeApplication.syncEngine.suggestResync()
    }
    override fun onPause() {
        super.onPause()
        lifeApplication.syncEngine.stopResync()
    }
    companion object {
        fun restartApp(context: Context) {
            val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            val componentName = intent?.component ?: return
            val mainIntent = Intent.makeRestartActivityTask(componentName)
            mainIntent.setPackage(context.packageName)
            context.startActivity(mainIntent)
            exitProcess(0)
        }
    }
}