package com.myxoz.life.lifecore.navigation

import android.content.Intent
import com.myxoz.life.lifecore.NavPath

class NavigationIntentProvider(private val rawIntent: Intent) {
    fun withNavigateTo(route: NavPath) = rawIntent.addNavigateToRouteExtra(route)
}