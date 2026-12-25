package com.myxoz.life.lifecore.navigation

import com.myxoz.life.lifecore.NavPath
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import kotlin.reflect.KClass

interface LocalNavigationProvider {
    fun navigate(route: NavPath, popupToHomeIfNecessary: Boolean = false)

    fun openCalendarAt(date: LocalDate)

    fun <T> navigateForResult(route: NavPath, callback: (T)->Unit)

    fun back()

    fun <T : NavPath> fullyNavigatedTo(destination: KClass<T>): Flow<Boolean>
}