package com.myxoz.life.map

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import com.myxoz.life.lifeui.theme.OldColors

@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
fun MapBoxMap(mapApplicationState: MapApplicationState){
    Scaffold(containerColor = OldColors.BACKGROUND) { innerPadding ->
        MapBoxMap(mapApplicationState, innerPadding)
        MapSheet(mapApplicationState, innerPadding)
    }
}