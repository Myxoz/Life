package com.myxoz.life.calendar.search.bottombar

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.feed.CalendarFeedApplicationState
import com.myxoz.life.calendar.search.DayAmountSelector
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize

@Composable
internal fun LifeBottomBar(
    calendarSuper: CalendarSuper,
    calendarApplicationState: CalendarFeedApplicationState
){
    Row(
        Modifier
            .padding(vertical = 7.dp, horizontal = 10.dp)
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
        ,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val search = calendarSuper.search
        val rowHeight = FontSize.LARGE.size.toDp() + 20.dp
        DayAmountSelector(calendarApplicationState.dayAmountWrapper, rowHeight)
        Spacer(Modifier.width(7.dp))
        SearchBarDisplayContent(rowHeight, search)
        Spacer(Modifier.width(2.dp))
        TargetButton(rowHeight, search)
        Spacer(Modifier.width(5.dp))
        MoreMenuButton(rowHeight)
    }
}
