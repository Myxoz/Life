package com.myxoz.life.lifeui.providers

import androidx.compose.runtime.staticCompositionLocalOf
import com.myxoz.life.lifecore.navigation.LocalNavigationProvider

val LocalNavigation = staticCompositionLocalOf<LocalNavigationProvider> {
    error("No ScreenProvider provided")
}