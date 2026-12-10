package com.myxoz.life.calendar.feed.popup

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DatePicker
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.feed.CalendarFeedApplicationState
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.ActionBar
import com.myxoz.life.lifeui.reusedcompose.UnmodalBottomSheet
import com.myxoz.life.lifeui.reusedcompose.datePickerColors
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R
import java.time.Instant
import java.time.ZoneId

@Composable
internal fun MainFeedDatePicker(calendarFeedApplicationState: CalendarFeedApplicationState){
    val isSelectDayVisible by calendarFeedApplicationState.isSelectDayVisible.collectAsState()

    UnmodalBottomSheet(isSelectDayVisible, { calendarFeedApplicationState.isSelectDayVisible.value = false }) {
        val datePickerState = rememberDatePickerState()
        DatePicker(datePickerState, colors = datePickerColors())
        ActionBar(
            {
                calendarFeedApplicationState.isSelectDayVisible.value = false
            },
            {
                Icon(
                    painterResource(R.drawable.close),
                    "Close",
                    Modifier.fillMaxSize(),
                    tint = Theme.onSecondaryContainer
                )
            },
            Theme.primaryContainer,
            {
                val selectedDay = datePickerState.selectedDateMillis?.let { millis ->
                    Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.of("UTC"))
                        .toLocalDate()
                } ?: return@ActionBar
                calendarFeedApplicationState.setDate(selectedDay)
                calendarFeedApplicationState.isSelectDayVisible.value = false
            }) {
            Text(
                "Auswählen",
                style = TypoStyle(
                    Theme.onSecondaryContainer,
                    FontSize.LARGE
                ).copy(fontWeight = FontWeight.W900)
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                painterResource(R.drawable.arrow_right),
                "Continue",
                tint = Theme.onSecondaryContainer,
                modifier = Modifier.height(20.dp)
            )
        }
    }
}

