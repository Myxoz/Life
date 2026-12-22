package com.myxoz.life.lifecore.navigation

import android.content.Intent
import com.myxoz.life.lifecore.NavPath
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun Intent.addNavigateToRouteExtra(route: NavPath): Intent =
    putExtra("targetRoute", Json.encodeToString(route))
