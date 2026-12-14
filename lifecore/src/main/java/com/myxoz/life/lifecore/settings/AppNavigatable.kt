package com.myxoz.life.lifecore.settings

import android.app.PendingIntent
import com.myxoz.life.lifecore.NavPath

interface AppNavigatable {
    fun navigateTo(route: NavPath): PendingIntent
}