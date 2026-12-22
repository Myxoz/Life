package com.myxoz.life

import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import com.myxoz.life.calendar.feed.CalendarFeedApplicationState
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifecore.navigation.LocalNavigationProvider
import com.myxoz.life.lifeui.navresultregistry.NavResultRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import kotlin.reflect.KClass

class LocalNavigationProviderImpl(
    private val nav: NavController,
    private val calendarFeedApplicationState: CalendarFeedApplicationState,
    private val navResultRegistry: NavResultRegistry
): LocalNavigationProvider {
    override fun navigate(route: NavPath) {
        if(route == NavPath.Home && nav.currentDestination?.hasRoute<NavPath.Home>() == false) {
            nav.popBackStack(NavPath.Home, false)
            return
        }
        if(
            (route as? NavPath.FullScreenSyncable)?.fullScreenable is FullScreenable.InitialEditing &&
            nav.previousBackStackEntry?.destination?.hasRoute<NavPath.Home>() == true
        ) {
            nav.navigate(route) {
                popUpTo(NavPath.Home)
            }
            return
        }
        nav.navigate(route)
    }

    override fun back() {
        nav.popBackStack()
    }

    override fun <T: NavPath> fullyNavigatedTo(destination: KClass<T>): Flow<Boolean> =
        nav.currentBackStackEntryFlow.map { it.destination.hasRoute(destination) }

    override fun openCalendarAt(date: LocalDate) {
        calendarFeedApplicationState.setDate(date)
        navigate(NavPath.Home)
    }

    override fun <T> navigateForResult(
        route: NavPath,
        callback: (T) -> Unit
    ) {
        navResultRegistry.register(callback)
        nav.navigate(route)
    }
}