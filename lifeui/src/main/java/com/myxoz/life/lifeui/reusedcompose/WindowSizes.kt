package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.unit.Dp

val WindowInfo.dpWidth: Dp
    @Composable
    get() = this.containerDpSize.width
val WindowInfo.dpHeight: Dp
    @Composable
    get() = this.containerDpSize.height

val windowPadding: PaddingValues
    @Composable get() = WindowInsets.systemBars.asPaddingValues(LocalDensity.current)
