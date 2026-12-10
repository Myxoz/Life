package com.myxoz.life.calendar.feed.popup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.myxoz.life.calendar.feed.CalendarFeedApplicationState
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.reusedcompose.UnmodalBottomSheet
import com.myxoz.life.lifeui.reusedcompose.rememberLastValidNonNull
import com.myxoz.life.lifeui.reusedcompose.rippleClick


@Composable
internal fun InstantEventSelectionPopup(calendarFeedApplicationState: CalendarFeedApplicationState) {
    val instantEvents by calendarFeedApplicationState.showInstantEventSelection.collectAsState()
    val nav = LocalNavigation.current
    UnmodalBottomSheet(
        !instantEvents.isNullOrEmpty(),
        {calendarFeedApplicationState.showInstantEventSelection.value = null},
    ) {
        val lastValid = rememberLastValidNonNull(instantEvents) ?: return@UnmodalBottomSheet
        Column {
            lastValid.forEach {
                Row {
                    Icon(painterResource(it.icon), it.subText)
                    Column {
                        Text(it.subText)
                        Text("Open", Modifier.rippleClick { it.openInstantEvent(calendarFeedApplicationState.instantEventOpener, nav) })
                    }
                }
            }
        }
    }
}